package org.dromara.xiye.service.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.dromara.common.core.exception.ServiceException;
import org.dromara.common.core.utils.StringUtils;
import org.dromara.common.mybatis.core.query.QueryBuilder;
import org.dromara.common.mybatis.utils.IdGeneratorUtil;
import org.dromara.common.satoken.utils.LoginHelper;
import org.dromara.xiye.domain.AiRecognitionItem;
import org.dromara.xiye.domain.AiRecognitionTask;
import org.dromara.xiye.domain.GoodsSku;
import org.dromara.xiye.domain.GoodsSpu;
import org.dromara.xiye.domain.InboundOrder;
import org.dromara.xiye.domain.InboundOrderItem;
import org.dromara.xiye.domain.bo.AiInboundConfirmBo;
import org.dromara.xiye.domain.bo.StockChangeCommand;
import org.dromara.xiye.domain.vo.AiInboundConfirmVo;
import org.dromara.xiye.mapper.AiRecognitionItemMapper;
import org.dromara.xiye.mapper.AiRecognitionTaskMapper;
import org.dromara.xiye.mapper.GoodsSkuMapper;
import org.dromara.xiye.mapper.GoodsSpuMapper;
import org.dromara.xiye.mapper.InboundOrderItemMapper;
import org.dromara.xiye.mapper.InboundOrderMapper;
import org.dromara.xiye.service.IXiyoAiInboundConfirmService;
import org.dromara.xiye.service.IXiyoStockDomainService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 西野序 AI 确认入库服务实现。
 *
 * @author Xiyo
 */
@RequiredArgsConstructor
@Service
@Slf4j
public class XiyoAiInboundConfirmServiceImpl implements IXiyoAiInboundConfirmService {

    private static final String TASK_STATUS_WAIT_CONFIRM = "wait_confirm";
    private static final String TASK_STATUS_CONFIRMING = "confirming";
    private static final String TASK_STATUS_CONFIRMED = "confirmed";
    private static final String ITEM_CONFIRM_STATUS_WAIT = "wait_confirm";
    private static final String ITEM_CONFIRM_STATUS_CONFIRMED = "confirmed";
    private static final String GOODS_STATUS_ON_SALE = "on_sale";
    private static final String SKU_STATUS_NORMAL = "normal";
    private static final String INBOUND_SOURCE_TYPE_AI = "ai";
    private static final String INBOUND_STATUS_CONFIRMED = "confirmed";
    private static final String STOCK_BIZ_TYPE_INBOUND = "inbound";
    private static final String DEFAULT_COLOR_NAME = "默认颜色";
    private static final String DEFAULT_SIZE_NAME = "均码";
    private static final DateTimeFormatter NO_FORMATTER = DateTimeFormatter.ofPattern("yyyyMMdd");

    private final AiRecognitionTaskMapper taskMapper;
    private final AiRecognitionItemMapper itemMapper;
    private final GoodsSpuMapper goodsSpuMapper;
    private final GoodsSkuMapper goodsSkuMapper;
    private final InboundOrderMapper inboundOrderMapper;
    private final InboundOrderItemMapper inboundOrderItemMapper;
    private final IXiyoStockDomainService stockDomainService;

    /**
     * 将待确认 AI 识别明细转为正式商品、SKU、入库单和库存。
     *
     * @param taskId AI识别任务ID
     * @param bo     确认入库请求
     * @return 入库确认结果
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public AiInboundConfirmVo confirmInbound(Long taskId, AiInboundConfirmBo bo) {
        validRequest(taskId, bo);
        AiRecognitionTask task = taskMapper.selectById(taskId);
        Long confirmStoreId = validTask(task, bo);
        lockTask(taskId);
        validNoExistingInbound(task);

        List<AiRecognitionItem> items = querySelectedItems(task, bo.getSelectedItemIds());
        validItems(items, bo.getSelectedItemIds().size());

        InboundOrder inboundOrder = createInboundOrder(task, confirmStoreId, bo, items);
        ConfirmCounter counter = new ConfirmCounter();
        Map<String, GoodsSpu> spuCache = new HashMap<>();
        for (AiRecognitionItem item : items) {
            GoodsSpu spu = findOrCreateSpu(task.getTenantId(), item, bo, spuCache, counter);
            GoodsSku sku = findOrCreateSku(task.getTenantId(), spu, item, bo, counter);
            createInboundItem(task.getTenantId(), inboundOrder.getInboundId(), spu, sku, item);
            increaseStock(task, inboundOrder, sku, item, bo);
            updateItemConfirmed(item.getItemId());
            counter.stockChangedCount++;
        }
        updateTaskConfirmed(taskId);
        return buildResult(inboundOrder, counter);
    }

    private void validRequest(Long taskId, AiInboundConfirmBo bo) {
        if (taskId == null) {
            throw new ServiceException("AI识别任务ID不能为空");
        }
        if (bo == null) {
            throw new ServiceException("确认入库请求不能为空");
        }
        if (bo.getSelectedItemIds() == null || bo.getSelectedItemIds().isEmpty()) {
            throw new ServiceException("请选择需要确认入库的识别明细");
        }
    }

    private Long validTask(AiRecognitionTask task, AiInboundConfirmBo bo) {
        if (task == null) {
            throw new ServiceException("AI识别任务不存在");
        }
        if (StringUtils.isBlank(task.getTenantId())) {
            throw new ServiceException("AI识别任务租户ID不能为空");
        }
        if (task.getStoreId() == null) {
            throw new ServiceException("AI识别任务门店ID不能为空，请重新识别后再确认入库");
        }
        if (bo.getStoreId() != null && !bo.getStoreId().equals(task.getStoreId())) {
            log.warn("AI确认入库门店不一致 taskId={} requestStoreId={} taskStoreId={} tenantId={}",
                task.getTaskId(), bo.getStoreId(), task.getStoreId(), task.getTenantId());
            throw new ServiceException("当前门店与AI识别任务门店不一致，请刷新任务后重试。");
        }
        if (!TASK_STATUS_WAIT_CONFIRM.equals(task.getStatus())) {
            throw new ServiceException("AI识别任务不是待确认状态，不能确认入库");
        }
        return task.getStoreId();
    }

    private void lockTask(Long taskId) {
        int rows = taskMapper.lambda()
            .set(AiRecognitionTask::getStatus, TASK_STATUS_CONFIRMING)
            .eq(AiRecognitionTask::getTaskId, taskId)
            .eq(AiRecognitionTask::getStatus, TASK_STATUS_WAIT_CONFIRM)
            .updateCount();
        if (rows == 0) {
            throw new ServiceException("AI识别任务正在确认或已确认，请勿重复提交");
        }
    }

    private void validNoExistingInbound(AiRecognitionTask task) {
        long count = inboundOrderMapper.selectCount(QueryBuilder.lambda(InboundOrder.class)
            .eqIfText(InboundOrder::getTenantId, task.getTenantId())
            .eqIfText(InboundOrder::getSourceType, INBOUND_SOURCE_TYPE_AI)
            .eqIfPresent(InboundOrder::getSourceTaskId, task.getTaskId())
            .build());
        if (count > 0) {
            throw new ServiceException("该AI识别任务已生成入库单，不能重复确认");
        }
    }

    private List<AiRecognitionItem> querySelectedItems(AiRecognitionTask task, List<Long> selectedItemIds) {
        return itemMapper.selectList(QueryBuilder.lambda(AiRecognitionItem.class)
            .eqIfText(AiRecognitionItem::getTenantId, task.getTenantId())
            .eqIfPresent(AiRecognitionItem::getTaskId, task.getTaskId())
            .inIfNotEmpty(AiRecognitionItem::getItemId, selectedItemIds)
            .build());
    }

    private void validItems(List<AiRecognitionItem> items, int selectedCount) {
        if (items == null || items.isEmpty()) {
            throw new ServiceException("未找到可确认入库的AI识别明细");
        }
        if (items.size() != selectedCount) {
            throw new ServiceException("部分AI识别明细不存在或不属于当前任务");
        }
        for (AiRecognitionItem item : items) {
            if (!ITEM_CONFIRM_STATUS_WAIT.equals(item.getConfirmStatus())) {
                throw new ServiceException("存在已确认或不可确认的AI识别明细");
            }
            if (StringUtils.isBlank(item.getGoodsName())) {
                throw new ServiceException("商品名称不能为空，请先补充后再确认入库");
            }
            if (item.getQty() == null || item.getQty() <= 0) {
                throw new ServiceException("入库数量必须大于0");
            }
            validPrice(item.getCostPrice(), "成本价");
            validPrice(item.getSalePrice(), "零售价");
            validPrice(item.getTagPrice(), "吊牌价");
        }
    }

    private void validPrice(BigDecimal price, String fieldName) {
        if (price != null && price.compareTo(BigDecimal.ZERO) < 0) {
            throw new ServiceException(fieldName + "不能为负数");
        }
    }

    private InboundOrder createInboundOrder(AiRecognitionTask task, Long storeId, AiInboundConfirmBo bo, List<AiRecognitionItem> items) {
        InboundOrder order = new InboundOrder();
        order.setTenantId(task.getTenantId());
        order.setStoreId(storeId);
        order.setInboundNo(generateInboundNo(task.getTenantId()));
        order.setSourceType(INBOUND_SOURCE_TYPE_AI);
        order.setSourceTaskId(task.getTaskId());
        order.setStatus(INBOUND_STATUS_CONFIRMED);
        order.setTotalQty(items.stream().mapToInt(AiRecognitionItem::getQty).sum());
        order.setTotalCostAmount(items.stream()
            .map(item -> defaultAmount(item.getCostPrice()).multiply(BigDecimal.valueOf(item.getQty())))
            .reduce(BigDecimal.ZERO, BigDecimal::add));
        order.setOperatorId(LoginHelper.getUserId());
        order.setConfirmTime(LocalDateTime.now());
        order.setRemark(bo.getRemark());
        inboundOrderMapper.insert(order);
        return order;
    }

    private GoodsSpu findOrCreateSpu(String tenantId, AiRecognitionItem item, AiInboundConfirmBo bo,
                                     Map<String, GoodsSpu> spuCache, ConfirmCounter counter) {
        String cacheKey = buildSpuCacheKey(item);
        GoodsSpu cached = spuCache.get(cacheKey);
        if (cached != null) {
            return cached;
        }
        GoodsSpu spu = querySpu(tenantId, item);
        if (spu == null) {
            if (!Boolean.TRUE.equals(bo.getAutoCreateGoods())) {
                throw new ServiceException("商品不存在且未开启自动创建商品：" + displayGoodsName(item));
            }
            spu = createSpu(tenantId, item);
            counter.createdSpuCount++;
        }
        spuCache.put(cacheKey, spu);
        return spu;
    }

    private GoodsSpu querySpu(String tenantId, AiRecognitionItem item) {
        if (StringUtils.isNotBlank(item.getStyleNo())) {
            GoodsSpu spu = goodsSpuMapper.selectOne(QueryBuilder.lambda(GoodsSpu.class)
                .eqIfText(GoodsSpu::getTenantId, tenantId)
                .eqIfText(GoodsSpu::getStyleNo, item.getStyleNo())
                .orderByAsc(GoodsSpu::getSpuId)
                .last("limit 1")
                .build());
            if (spu != null) {
                return spu;
            }
        }
        if (StringUtils.isNotBlank(item.getGoodsName())) {
            return goodsSpuMapper.selectOne(QueryBuilder.lambda(GoodsSpu.class)
                .eqIfText(GoodsSpu::getTenantId, tenantId)
                .eqIfText(GoodsSpu::getGoodsName, item.getGoodsName())
                .orderByAsc(GoodsSpu::getSpuId)
                .last("limit 1")
                .build());
        }
        return null;
    }

    private GoodsSpu createSpu(String tenantId, AiRecognitionItem item) {
        GoodsSpu spu = new GoodsSpu();
        spu.setTenantId(tenantId);
        spu.setGoodsName(item.getGoodsName());
        spu.setStyleNo(item.getStyleNo());
        spu.setStatus(GOODS_STATUS_ON_SALE);
        spu.setRemark("AI识别自动创建");
        goodsSpuMapper.insert(spu);
        return spu;
    }

    private GoodsSku findOrCreateSku(String tenantId, GoodsSpu spu, AiRecognitionItem item, AiInboundConfirmBo bo,
                                     ConfirmCounter counter) {
        String colorName = StringUtils.blankToDefault(item.getColorName(), DEFAULT_COLOR_NAME);
        String sizeName = StringUtils.blankToDefault(item.getSizeName(), DEFAULT_SIZE_NAME);
        GoodsSku sku = goodsSkuMapper.selectOne(QueryBuilder.lambda(GoodsSku.class)
            .eqIfText(GoodsSku::getTenantId, tenantId)
            .eqIfPresent(GoodsSku::getSpuId, spu.getSpuId())
            .eqIfText(GoodsSku::getColorName, colorName)
            .eqIfText(GoodsSku::getSizeName, sizeName)
            .last("limit 1")
            .build());
        if (sku == null) {
            if (!Boolean.TRUE.equals(bo.getAutoCreateSku())) {
                throw new ServiceException("SKU不存在且未开启自动创建SKU：" + displayGoodsName(item));
            }
            sku = createSku(tenantId, spu.getSpuId(), item, colorName, sizeName);
            counter.createdSkuCount++;
            return sku;
        }
        if (Boolean.TRUE.equals(bo.getOverwritePrice())) {
            sku.setCostPrice(item.getCostPrice());
            sku.setSalePrice(item.getSalePrice());
            sku.setTagPrice(item.getTagPrice());
            goodsSkuMapper.updateById(sku);
        }
        return sku;
    }

    private GoodsSku createSku(String tenantId, Long spuId, AiRecognitionItem item, String colorName, String sizeName) {
        GoodsSku sku = new GoodsSku();
        sku.setTenantId(tenantId);
        sku.setSpuId(spuId);
        sku.setSkuCode(generateSkuCode(tenantId));
        sku.setBarcode(generateBarcode(tenantId));
        sku.setColorName(colorName);
        sku.setSizeName(sizeName);
        sku.setCostPrice(item.getCostPrice());
        sku.setSalePrice(item.getSalePrice());
        sku.setTagPrice(item.getTagPrice());
        sku.setWarnStock(0);
        sku.setStatus(SKU_STATUS_NORMAL);
        sku.setRemark("AI识别自动创建");
        goodsSkuMapper.insert(sku);
        return sku;
    }

    private void createInboundItem(String tenantId, Long inboundId, GoodsSpu spu, GoodsSku sku, AiRecognitionItem item) {
        InboundOrderItem inboundItem = new InboundOrderItem();
        inboundItem.setTenantId(tenantId);
        inboundItem.setInboundId(inboundId);
        inboundItem.setSpuId(spu.getSpuId());
        inboundItem.setSkuId(sku.getSkuId());
        inboundItem.setBarcode(sku.getBarcode());
        inboundItem.setGoodsName(spu.getGoodsName());
        inboundItem.setColorName(sku.getColorName());
        inboundItem.setSizeName(sku.getSizeName());
        inboundItem.setQty(item.getQty());
        inboundItem.setCostPrice(item.getCostPrice());
        inboundItem.setSalePrice(item.getSalePrice());
        inboundItem.setTagPrice(item.getTagPrice());
        inboundOrderItemMapper.insert(inboundItem);
    }

    private void increaseStock(AiRecognitionTask task, InboundOrder inboundOrder, GoodsSku sku,
                               AiRecognitionItem item, AiInboundConfirmBo bo) {
        StockChangeCommand command = new StockChangeCommand();
        command.setTenantId(task.getTenantId());
        command.setStoreId(inboundOrder.getStoreId());
        command.setSkuId(sku.getSkuId());
        command.setChangeQty(item.getQty());
        command.setBizType(STOCK_BIZ_TYPE_INBOUND);
        command.setBizId(inboundOrder.getInboundId());
        command.setBizNo(inboundOrder.getInboundNo());
        command.setOperatorId(LoginHelper.getUserId());
        command.setRemark(bo.getRemark());
        stockDomainService.increaseStock(command);
    }

    private void updateItemConfirmed(Long itemId) {
        itemMapper.lambda()
            .set(AiRecognitionItem::getConfirmStatus, ITEM_CONFIRM_STATUS_CONFIRMED)
            .eq(AiRecognitionItem::getItemId, itemId)
            .eq(AiRecognitionItem::getConfirmStatus, ITEM_CONFIRM_STATUS_WAIT)
            .update();
    }

    private void updateTaskConfirmed(Long taskId) {
        taskMapper.lambda()
            .set(AiRecognitionTask::getStatus, TASK_STATUS_CONFIRMED)
            .set(AiRecognitionTask::getConfirmTime, LocalDateTime.now())
            .eq(AiRecognitionTask::getTaskId, taskId)
            .eq(AiRecognitionTask::getStatus, TASK_STATUS_CONFIRMING)
            .update();
    }

    private AiInboundConfirmVo buildResult(InboundOrder order, ConfirmCounter counter) {
        AiInboundConfirmVo vo = new AiInboundConfirmVo();
        vo.setInboundId(order.getInboundId());
        vo.setInboundNo(order.getInboundNo());
        vo.setTotalQty(order.getTotalQty());
        vo.setTotalCostAmount(order.getTotalCostAmount());
        vo.setCreatedSpuCount(counter.createdSpuCount);
        vo.setCreatedSkuCount(counter.createdSkuCount);
        vo.setStockChangedCount(counter.stockChangedCount);
        return vo;
    }

    private String buildSpuCacheKey(AiRecognitionItem item) {
        if (StringUtils.isNotBlank(item.getStyleNo())) {
            return "style:" + item.getStyleNo();
        }
        return "name:" + item.getGoodsName();
    }

    private String displayGoodsName(AiRecognitionItem item) {
        return item.getGoodsName();
    }

    private String generateInboundNo(String tenantId) {
        for (int i = 0; i < 5; i++) {
            String id = IdGeneratorUtil.nextId();
            String suffix = id.length() > 8 ? id.substring(id.length() - 8) : id;
            String inboundNo = "RK" + NO_FORMATTER.format(LocalDateTime.now()) + suffix;
            long count = inboundOrderMapper.selectCount(QueryBuilder.lambda(InboundOrder.class)
                .eqIfText(InboundOrder::getTenantId, tenantId)
                .eqIfText(InboundOrder::getInboundNo, inboundNo)
                .build());
            if (count == 0) {
                return inboundNo;
            }
        }
        throw new ServiceException("入库单号生成失败，请重试");
    }

    private String generateBarcode(String tenantId) {
        for (int i = 0; i < 5; i++) {
            String id = IdGeneratorUtil.nextId();
            String suffix = id.length() > 10 ? id.substring(id.length() - 10) : id;
            String barcode = "XY" + NO_FORMATTER.format(LocalDateTime.now()) + suffix;
            long count = goodsSkuMapper.selectCount(QueryBuilder.lambda(GoodsSku.class)
                .eqIfText(GoodsSku::getTenantId, tenantId)
                .eqIfText(GoodsSku::getBarcode, barcode)
                .build());
            if (count == 0) {
                return barcode;
            }
        }
        throw new ServiceException("商品条码生成失败，请重试");
    }

    private String generateSkuCode(String tenantId) {
        for (int i = 0; i < 5; i++) {
            String id = IdGeneratorUtil.nextId();
            String suffix = id.length() > 10 ? id.substring(id.length() - 10) : id;
            String skuCode = "SKU" + NO_FORMATTER.format(LocalDateTime.now()) + suffix;
            long count = goodsSkuMapper.selectCount(QueryBuilder.lambda(GoodsSku.class)
                .eqIfText(GoodsSku::getTenantId, tenantId)
                .eqIfText(GoodsSku::getSkuCode, skuCode)
                .build());
            if (count == 0) {
                return skuCode;
            }
        }
        throw new ServiceException("SKU编码生成失败，请重试");
    }

    private BigDecimal defaultAmount(BigDecimal amount) {
        return amount == null ? BigDecimal.ZERO : amount;
    }

    private static class ConfirmCounter {
        private int createdSpuCount;
        private int createdSkuCount;
        private int stockChangedCount;
    }

}
