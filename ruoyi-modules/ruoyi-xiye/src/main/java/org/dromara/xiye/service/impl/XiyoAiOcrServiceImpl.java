package org.dromara.xiye.service.impl;

import cn.hutool.core.util.RandomUtil;
import lombok.RequiredArgsConstructor;
import org.dromara.common.core.exception.ServiceException;
import org.dromara.common.core.utils.StringUtils;
import org.dromara.common.json.utils.JsonUtils;
import org.dromara.common.mybatis.core.query.QueryBuilder;
import org.dromara.common.satoken.utils.LoginHelper;
import org.dromara.system.domain.vo.SysOssVo;
import org.dromara.system.service.ISysOssService;
import org.dromara.xiye.ai.AiOcrClient;
import org.dromara.xiye.ai.domain.AiOcrConfig;
import org.dromara.xiye.ai.domain.AiOcrItem;
import org.dromara.xiye.ai.domain.AiOcrResult;
import org.dromara.xiye.domain.AiRecognitionImage;
import org.dromara.xiye.domain.AiRecognitionItem;
import org.dromara.xiye.domain.AiRecognitionTask;
import org.dromara.xiye.domain.Store;
import org.dromara.xiye.domain.bo.AiRecognizeBo;
import org.dromara.xiye.domain.vo.AiRecognizeVo;
import org.dromara.xiye.domain.vo.AiRecognitionImageVo;
import org.dromara.xiye.domain.vo.AiRecognitionItemVo;
import org.dromara.xiye.domain.vo.AiRecognitionTaskDetailVo;
import org.dromara.xiye.mapper.AiRecognitionImageMapper;
import org.dromara.xiye.mapper.AiRecognitionItemMapper;
import org.dromara.xiye.mapper.AiRecognitionTaskMapper;
import org.dromara.xiye.mapper.StoreMapper;
import org.dromara.xiye.service.IXiyoAiConfigService;
import org.dromara.xiye.service.IXiyoAiOcrService;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Base64;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 西野序 AI OCR 识别服务实现。
 *
 * @author Xiyo
 */
@RequiredArgsConstructor
@Service
public class XiyoAiOcrServiceImpl implements IXiyoAiOcrService {

    private static final String TASK_STATUS_RECOGNIZING = "recognizing";
    private static final String TASK_STATUS_WAIT_CONFIRM = "wait_confirm";
    private static final String TASK_STATUS_FAILED = "failed";
    private static final String IMAGE_STATUS_PENDING = "pending";
    private static final String IMAGE_STATUS_SUCCESS = "success";
    private static final String IMAGE_STATUS_FAILED = "failed";
    private static final String ITEM_CONFIRM_STATUS_WAIT = "wait_confirm";
    private static final String MANUAL_EDITED_NO = "N";
    private static final String DEFAULT_TEST_TENANT_ID = "xiyo-demo";
    private static final String DEFAULT_TEST_STORE_NAME = "西湖银泰女装店";
    private static final String DEFAULT_TEST_STORE_CODE = "XYO-DEMO-STORE";
    private static final String STORE_STATUS_NORMAL = "normal";
    private static final String YES = "Y";
    private static final DateTimeFormatter TASK_NO_FORMATTER = DateTimeFormatter.ofPattern("yyyyMMddHHmmssSSS");

    private final IXiyoAiConfigService xiyoAiConfigService;
    private final AiOcrClient aiOcrClient;
    private final ISysOssService sysOssService;
    private final StoreMapper storeMapper;
    private final AiRecognitionTaskMapper taskMapper;
    private final AiRecognitionImageMapper imageMapper;
    private final AiRecognitionItemMapper itemMapper;

    /**
     * 创建 AI 识别任务并写入待确认明细。
     *
     * @param bo 识别请求
     * @return 识别任务响应
     */
    @Override
    public AiRecognizeVo recognize(AiRecognizeBo bo) {
        AiOcrConfig config = xiyoAiConfigService.getRuntimeConfig();
        validRequest(bo, config);
        Store store = resolveStoreForRecognize(bo);
        List<ImageInput> images = resolveImages(bo);
        validImageCount(images, config);

        AiRecognitionTask task = createTask(bo, store.getTenantId(), images.size(), config);
        List<RecognizeImage> imageRecords = createImageRecords(task, images);

        int itemCount = 0;
        int successImageCount = 0;
        List<BigDecimal> confidences = new ArrayList<>();
        List<String> warnings = new ArrayList<>();
        List<String> failReasons = new ArrayList<>();
        for (RecognizeImage recognizeImage : imageRecords) {
            AiRecognitionImage image = recognizeImage.image();
            try {
                AiOcrResult result = aiOcrClient.recognize(config, List.of(recognizeImage.aiImageUrl()));
                if (result.getWarnings() != null) {
                    warnings.addAll(result.getWarnings());
                }
                List<AiOcrItem> items = result.getItems() == null ? List.of() : result.getItems();
                for (AiOcrItem item : items) {
                    normalizeItem(item, warnings);
                    insertRecognitionItem(task, image, item);
                    if (item.getConfidence() != null) {
                        confidences.add(normalizeConfidence(item.getConfidence()));
                    }
                }
                itemCount += items.size();
                successImageCount++;
                updateImageStatus(image.getImageId(), IMAGE_STATUS_SUCCESS, null);
            } catch (ServiceException e) {
                String reason = summarize(e.getMessage());
                failReasons.add(reason);
                updateImageStatus(image.getImageId(), IMAGE_STATUS_FAILED, reason);
            } catch (Exception e) {
                String reason = summarize(e.getMessage());
                failReasons.add(reason);
                updateImageStatus(image.getImageId(), IMAGE_STATUS_FAILED, reason);
            }
        }

        BigDecimal avgConfidence = avgConfidence(confidences);
        if (successImageCount == 0) {
            String reason = failReasons.isEmpty() ? "AI识别失败" : failReasons.getFirst();
            updateTaskResult(task.getTaskId(), TASK_STATUS_FAILED, itemCount, avgConfidence, reason);
            warnings.add(reason);
            return buildResult(task, TASK_STATUS_FAILED, itemCount, avgConfidence, "识别失败：" + reason, warnings);
        }

        warnings.addAll(failReasons);
        String message = failReasons.isEmpty() ? "识别完成，等待人工确认入库" : "识别完成，部分图片失败";
        updateTaskResult(task.getTaskId(), TASK_STATUS_WAIT_CONFIRM, itemCount, avgConfidence, bo.getRemark());
        return buildResult(task, TASK_STATUS_WAIT_CONFIRM, itemCount, avgConfidence, message, warnings);
    }

    /**
     * 查询 AI 识别任务详情。
     *
     * @param taskId 识别任务ID
     * @return 识别任务详情
     */
    @Override
    public AiRecognitionTaskDetailVo queryDetail(Long taskId) {
        AiRecognitionTask task = taskMapper.selectById(taskId);
        if (task == null) {
            throw new ServiceException("AI识别任务不存在");
        }
        AiRecognitionTaskDetailVo vo = new AiRecognitionTaskDetailVo();
        vo.setTaskId(task.getTaskId());
        vo.setTenantId(task.getTenantId());
        vo.setStoreId(task.getStoreId());
        vo.setTaskNo(task.getTaskNo());
        vo.setSourceType(task.getSourceType());
        vo.setImageCount(task.getImageCount());
        vo.setStatus(task.getStatus());
        vo.setAvgConfidence(task.getAvgConfidence());
        vo.setQuotaCost(task.getQuotaCost());
        vo.setOperatorId(task.getOperatorId());
        vo.setConfirmTime(task.getConfirmTime());
        vo.setRemark(task.getRemark());
        List<AiRecognitionImageVo> images = imageMapper.selectVoList(QueryBuilder.lambda(AiRecognitionImage.class)
            .eqIfText(AiRecognitionImage::getTenantId, task.getTenantId())
            .eqIfPresent(AiRecognitionImage::getTaskId, task.getTaskId())
            .orderByAsc(AiRecognitionImage::getImageSort)
            .build());
        List<AiRecognitionItemVo> items = queryTaskItems(task.getTenantId(), task.getTaskId());
        vo.setImages(images);
        vo.setItems(items);
        vo.setWarnings(buildWarnings(images, items));
        return vo;
    }

    private void validRequest(AiRecognizeBo bo, AiOcrConfig config) {
        if (config == null || !Boolean.TRUE.equals(config.getEnabled())) {
            throw new ServiceException("AI OCR未启用，请先在平台总后台启用AI识别");
        }
        if (StringUtils.isNotBlank(config.getProvider()) && !"newapi".equalsIgnoreCase(config.getProvider())
            && !"openai-compatible".equalsIgnoreCase(config.getProvider())) {
            throw new ServiceException("暂不支持的AI OCR提供方：" + config.getProvider());
        }
        if (StringUtils.isBlank(config.getBaseUrl())) {
            throw new ServiceException("AI OCR base-url不能为空");
        }
        if (StringUtils.isBlank(config.getApiKey())) {
            throw new ServiceException("AI OCR api-key不能为空");
        }
        if (StringUtils.isBlank(config.getModel())) {
            throw new ServiceException("AI OCR model不能为空");
        }
        if (bo == null) {
            throw new ServiceException("AI识别请求不能为空");
        }
        boolean hasOssIds = bo.getImageOssIds() != null && bo.getImageOssIds().stream().anyMatch(id -> id != null);
        boolean hasUrls = bo.getImageUrls() != null && bo.getImageUrls().stream().anyMatch(StringUtils::isNotBlank);
        if (!hasOssIds && !hasUrls) {
            throw new ServiceException("识别图片不能为空");
        }
    }

    /**
     * 测试阶段自动解析门店。未传或传入无效门店时，回退到当前演示租户的默认门店。
     */
    private Store resolveStoreForRecognize(AiRecognizeBo bo) {
        if (bo.getStoreId() != null) {
            Store store = storeMapper.selectById(bo.getStoreId());
            if (store != null && StringUtils.isNotBlank(store.getTenantId())) {
                return store;
            }
        }
        Store store = storeMapper.lambda()
            .eq(Store::getTenantId, DEFAULT_TEST_TENANT_ID)
            .eq(Store::getStoreCode, DEFAULT_TEST_STORE_CODE)
            .one();
        if (store == null) {
            store = createDefaultTestStore();
        }
        bo.setStoreId(store.getStoreId());
        return store;
    }

    private Store createDefaultTestStore() {
        Store store = new Store();
        store.setTenantId(DEFAULT_TEST_TENANT_ID);
        store.setStoreName(DEFAULT_TEST_STORE_NAME);
        store.setStoreCode(DEFAULT_TEST_STORE_CODE);
        store.setContactName("测试老板");
        store.setContactPhone("13800000000");
        store.setAddress("杭州西湖银泰");
        store.setIsDefault(YES);
        store.setStatus(STORE_STATUS_NORMAL);
        store.setRemark("AI入库测试自动创建门店，后续正式商户绑定后可删除");
        storeMapper.insert(store);
        return store;
    }

    private List<ImageInput> resolveImages(AiRecognizeBo bo) {
        Map<String, ImageInput> result = new LinkedHashMap<>();
        List<String> resolvedUrls = new ArrayList<>();
        if (bo.getImageOssIds() != null && !bo.getImageOssIds().isEmpty()) {
            List<Long> ossIds = bo.getImageOssIds().stream()
                .filter(id -> id != null)
                .distinct()
                .toList();
            if (!ossIds.isEmpty()) {
                List<SysOssVo> ossList = sysOssService.listByIds(ossIds);
                Map<Long, SysOssVo> ossMap = new LinkedHashMap<>();
                if (ossList != null) {
                    ossList.forEach(oss -> ossMap.put(oss.getOssId(), oss));
                }
                for (Long ossId : ossIds) {
                    SysOssVo oss = ossMap.get(ossId);
                    if (oss == null || StringUtils.isBlank(oss.getUrl())) {
                        throw new ServiceException("OSS图片不存在或URL为空：" + ossId);
                    }
                    String imageUrl = normalizePublicImageUrl(oss.getUrl());
                    result.putIfAbsent("oss:" + ossId, new ImageInput(ossId, imageUrl, buildAiImageUrl(oss, imageUrl)));
                    resolvedUrls.add(imageUrl);
                }
            }
        }
        if (bo.getImageUrls() != null && !bo.getImageUrls().isEmpty()) {
            bo.getImageUrls().stream()
                .filter(StringUtils::isNotBlank)
                .map(String::trim)
                .map(this::normalizePublicImageUrl)
                .distinct()
                .filter(url -> !resolvedUrls.contains(url))
                .forEach(url -> result.putIfAbsent("url:" + url, new ImageInput(null, url, url)));
        }
        return new ArrayList<>(result.values());
    }

    /**
     * 当前七牛自定义域名被 OSS S3 URL 拼成 bucket.domain，这里先规整为可公网访问的 CDN 地址。
     */
    private String normalizePublicImageUrl(String imageUrl) {
        if (StringUtils.isBlank(imageUrl)) {
            return imageUrl;
        }
        return imageUrl.trim().replace("://xiaolandao.img.aiaiaidh.com/", "://img.aiaiaidh.com/");
    }

    /**
     * 有 OSS ID 时优先转 data URL 发送给视觉模型，避免模型服务器无法下载对象存储公网地址。
     */
    private String buildAiImageUrl(SysOssVo oss, String fallbackUrl) {
        if (oss == null || oss.getOssId() == null) {
            return fallbackUrl;
        }
        try {
            ResponseEntity<byte[]> response = sysOssService.download(oss.getOssId());
            byte[] body = response.getBody();
            if (body == null || body.length == 0) {
                return fallbackUrl;
            }
            String contentType = resolveImageContentType(response, oss);
            return "data:" + contentType + ";base64," + Base64.getEncoder().encodeToString(body);
        } catch (Exception e) {
            return fallbackUrl;
        }
    }

    private String resolveImageContentType(ResponseEntity<byte[]> response, SysOssVo oss) {
        MediaType mediaType = response.getHeaders().getContentType();
        if (mediaType != null && StringUtils.isNotBlank(mediaType.toString())) {
            return mediaType.toString();
        }
        String suffix = oss == null ? null : oss.getFileSuffix();
        if (".jpg".equalsIgnoreCase(suffix) || ".jpeg".equalsIgnoreCase(suffix)) {
            return MediaType.IMAGE_JPEG_VALUE;
        }
        if (".webp".equalsIgnoreCase(suffix)) {
            return "image/webp";
        }
        return MediaType.IMAGE_PNG_VALUE;
    }

    private void validImageCount(List<ImageInput> images, AiOcrConfig config) {
        if (images.isEmpty()) {
            throw new ServiceException("识别图片不能为空");
        }
        int maxImageCount = defaultValue(config.getMaxImageCount(), 8);
        if (maxImageCount > 0 && images.size() > maxImageCount) {
            throw new ServiceException("识别图片数量不能超过 " + maxImageCount + " 张");
        }
    }

    private AiRecognitionTask createTask(AiRecognizeBo bo, String tenantId, int imageCount, AiOcrConfig config) {
        AiRecognitionTask task = new AiRecognitionTask();
        task.setTenantId(tenantId);
        task.setStoreId(bo.getStoreId());
        task.setTaskNo(generateTaskNo());
        task.setSourceType(StringUtils.blankToDefault(bo.getSourceType(), "image"));
        task.setImageCount(imageCount);
        task.setStatus(TASK_STATUS_RECOGNIZING);
        task.setQuotaCost(imageCount * defaultValue(config.getQuotaCostPerRecognize(), 1));
        task.setOperatorId(LoginHelper.getUserId());
        task.setRemark(bo.getRemark());
        taskMapper.insert(task);
        return task;
    }

    private List<RecognizeImage> createImageRecords(AiRecognitionTask task, List<ImageInput> images) {
        List<RecognizeImage> result = new ArrayList<>(images.size());
        for (int i = 0; i < images.size(); i++) {
            ImageInput input = images.get(i);
            AiRecognitionImage image = new AiRecognitionImage();
            image.setTenantId(task.getTenantId());
            image.setTaskId(task.getTaskId());
            image.setImageSort(i + 1);
            image.setOssId(input.ossId());
            image.setImageUrl(input.imageUrl());
            image.setStatus(IMAGE_STATUS_PENDING);
            imageMapper.insert(image);
            result.add(new RecognizeImage(image, input.aiImageUrl()));
        }
        return result;
    }

    private void insertRecognitionItem(AiRecognitionTask task, AiRecognitionImage image, AiOcrItem item) {
        AiRecognitionItem entity = new AiRecognitionItem();
        entity.setTenantId(task.getTenantId());
        entity.setTaskId(task.getTaskId());
        entity.setImageId(image.getImageId());
        entity.setGoodsName(item.getGoodsName());
        entity.setStyleNo(item.getStyleNo());
        entity.setColorName(item.getColorName());
        entity.setSizeName(item.getSizeName());
        entity.setQty(item.getQty());
        entity.setCostPrice(item.getCostPrice());
        entity.setSalePrice(item.getSalePrice());
        entity.setTagPrice(item.getTagPrice());
        entity.setConfidence(normalizeConfidence(item.getConfidence()));
        entity.setConfidenceJson(item.getConfidenceJson() == null ? null : JsonUtils.toJsonString(item.getConfidenceJson()));
        entity.setManualEdited(MANUAL_EDITED_NO);
        entity.setConfirmStatus(ITEM_CONFIRM_STATUS_WAIT);
        entity.setRemark(StringUtils.blankToDefault(item.getWarningMessage(), item.getRemark()));
        itemMapper.insert(entity);
    }

    private void updateImageStatus(Long imageId, String status, String failReason) {
        imageMapper.lambda()
            .set(AiRecognitionImage::getStatus, status)
            .set(AiRecognitionImage::getFailReason, failReason)
            .eq(AiRecognitionImage::getImageId, imageId)
            .update();
    }

    private void updateTaskResult(Long taskId, String status, Integer itemCount, BigDecimal avgConfidence, String remark) {
        taskMapper.lambda()
            .set(AiRecognitionTask::getStatus, status)
            .set(AiRecognitionTask::getAvgConfidence, avgConfidence)
            .set(AiRecognitionTask::getRemark, remark)
            .eq(AiRecognitionTask::getTaskId, taskId)
            .update();
    }

    private BigDecimal avgConfidence(List<BigDecimal> confidences) {
        List<BigDecimal> validConfidences = confidences.stream()
            .filter(confidence -> confidence != null)
            .toList();
        if (validConfidences.isEmpty()) {
            return null;
        }
        BigDecimal sum = validConfidences.stream().reduce(BigDecimal.ZERO, BigDecimal::add);
        return sum.divide(BigDecimal.valueOf(validConfidences.size()), 2, RoundingMode.HALF_UP);
    }

    private BigDecimal normalizeConfidence(BigDecimal confidence) {
        if (confidence == null) {
            return null;
        }
        if (confidence.compareTo(BigDecimal.ZERO) < 0) {
            return BigDecimal.ZERO;
        }
        if (confidence.compareTo(BigDecimal.ONE) > 0) {
            return BigDecimal.ONE;
        }
        return confidence.setScale(2, RoundingMode.HALF_UP);
    }

    private AiRecognizeVo buildResult(AiRecognitionTask task, String status, Integer itemCount,
                                      BigDecimal avgConfidence, String message, List<String> warnings) {
        AiRecognizeVo vo = new AiRecognizeVo();
        vo.setTaskId(task.getTaskId());
        vo.setTaskNo(task.getTaskNo());
        vo.setStoreId(task.getStoreId());
        vo.setStatus(status);
        vo.setItemCount(itemCount);
        vo.setAvgConfidence(avgConfidence);
        vo.setQuotaCost(task.getQuotaCost());
        vo.setItems(queryTaskItems(task.getTenantId(), task.getTaskId()));
        vo.setWarnings(warnings == null ? List.of() : warnings.stream().filter(StringUtils::isNotBlank).distinct().toList());
        vo.setMessage(message);
        return vo;
    }

    private void normalizeItem(AiOcrItem item, List<String> warnings) {
        if (item.getQty() == null || item.getQty() <= 0) {
            item.setQty(1);
            warnings.add("存在数量为空或小于等于0的识别结果，已默认按1件处理");
        }
        item.setCostPrice(normalizePrice(item.getCostPrice(), "成本价", warnings));
        item.setSalePrice(normalizePrice(item.getSalePrice(), "零售价", warnings));
        item.setTagPrice(normalizePrice(item.getTagPrice(), "吊牌价", warnings));
        item.setConfidence(normalizeConfidence(item.getConfidence()));
    }

    private BigDecimal normalizePrice(BigDecimal price, String fieldName, List<String> warnings) {
        if (price == null) {
            return BigDecimal.ZERO;
        }
        if (price.compareTo(BigDecimal.ZERO) < 0) {
            warnings.add("存在" + fieldName + "小于0的识别结果，已按0处理");
            return BigDecimal.ZERO;
        }
        return price.setScale(2, RoundingMode.HALF_UP);
    }

    private List<AiRecognitionItemVo> queryTaskItems(String tenantId, Long taskId) {
        return itemMapper.selectVoList(QueryBuilder.lambda(AiRecognitionItem.class)
            .eqIfText(AiRecognitionItem::getTenantId, tenantId)
            .eqIfPresent(AiRecognitionItem::getTaskId, taskId)
            .orderByAsc(AiRecognitionItem::getCreateTime)
            .build());
    }

    private List<String> buildWarnings(List<AiRecognitionImageVo> images, List<AiRecognitionItemVo> items) {
        List<String> warnings = new ArrayList<>();
        if (images != null) {
            images.stream()
                .filter(image -> IMAGE_STATUS_FAILED.equals(image.getStatus()))
                .map(AiRecognitionImageVo::getFailReason)
                .filter(StringUtils::isNotBlank)
                .forEach(warnings::add);
        }
        if (items != null) {
            items.stream()
                .map(AiRecognitionItemVo::getRemark)
                .filter(StringUtils::isNotBlank)
                .forEach(warnings::add);
        }
        return warnings.stream().distinct().toList();
    }

    private String generateTaskNo() {
        return "AI" + TASK_NO_FORMATTER.format(LocalDateTime.now()) + RandomUtil.randomNumbers(4);
    }

    private String summarize(String text) {
        if (StringUtils.isBlank(text)) {
            return "AI识别失败";
        }
        String value = text.replaceAll("\\s+", " ").trim();
        return value.length() > 200 ? value.substring(0, 200) : value;
    }

    private int defaultValue(Integer value, int defaultValue) {
        return value == null ? defaultValue : value;
    }

    private record ImageInput(Long ossId, String imageUrl, String aiImageUrl) {
    }

    private record RecognizeImage(AiRecognitionImage image, String aiImageUrl) {
    }

}
