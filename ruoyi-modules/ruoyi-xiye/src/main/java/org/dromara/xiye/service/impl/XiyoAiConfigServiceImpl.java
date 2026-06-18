package org.dromara.xiye.service.impl;

import cn.hutool.http.ContentType;
import cn.hutool.http.HttpRequest;
import cn.hutool.http.HttpResponse;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.dromara.common.core.constant.CacheNames;
import org.dromara.common.core.exception.ServiceException;
import org.dromara.common.core.utils.StringUtils;
import org.dromara.common.json.utils.JsonUtils;
import org.dromara.common.redis.utils.CacheUtils;
import org.dromara.system.domain.SysConfig;
import org.dromara.system.mapper.SysConfigMapper;
import org.dromara.xiye.ai.domain.AiOcrConfig;
import org.dromara.xiye.domain.bo.AiConfigBo;
import org.dromara.xiye.domain.vo.AiConfigTestVo;
import org.dromara.xiye.domain.vo.AiConfigVo;
import org.dromara.xiye.service.IXiyoAiConfigService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 西野序平台 AI 接口配置服务实现。
 *
 * @author Xiyo
 */
@RequiredArgsConstructor
@Service
public class XiyoAiConfigServiceImpl implements IXiyoAiConfigService {

    private static final String KEY_ENABLED = "xiyo.ai.enabled";
    private static final String KEY_PROVIDER = "xiyo.ai.provider";
    private static final String KEY_BASE_URL = "xiyo.ai.base-url";
    private static final String KEY_API_KEY = "xiyo.ai.api-key";
    private static final String KEY_MODEL = "xiyo.ai.model";
    private static final String KEY_TIMEOUT_SECONDS = "xiyo.ai.timeout-seconds";
    private static final String KEY_MAX_IMAGE_COUNT = "xiyo.ai.max-image-count";
    private static final String KEY_MAX_RETRY_COUNT = "xiyo.ai.max-retry-count";
    private static final String KEY_QUOTA_COST = "xiyo.ai.quota-cost-per-recognize";
    private static final String KEY_PROMPT = "xiyo.ai.prompt";
    private static final String KEY_RECORD_RAW_RESPONSE = "xiyo.ai.record-raw-response";
    private static final String CONFIG_TYPE_NO = "N";
    private static final int SYS_CONFIG_VALUE_LIMIT = 500;
    private static final String MASK_VALUE = "********";
    private static final String COMPLETIONS_PATH = "/chat/completions";
    private static final String V1_COMPLETIONS_PATH = "/v1/chat/completions";
    private static final String DEFAULT_PROMPT = """
        识别服装进货单、聊天截图、Excel截图、吊牌或纸质清单。只返回JSON：{"items":[{"goodsName":null,"styleNo":null,"colorName":null,"sizeName":null,"qty":1,"costPrice":0,"salePrice":0,"tagPrice":0,"confidence":0.8,"warningMessage":""}],"warnings":[]}。无法识别填null，数量默认1，价格默认0，confidence范围0到1。
        """;

    private final SysConfigMapper sysConfigMapper;

    /**
     * 查询 AI 接口配置，API Key 脱敏返回。
     *
     * @return AI接口配置
     */
    @Override
    public AiConfigVo getConfig() {
        return toVo(loadConfig(), true);
    }

    /**
     * 查询 AI OCR 运行时配置。
     *
     * @return AI OCR运行时配置
     */
    @Override
    public AiOcrConfig getRuntimeConfig() {
        AiRuntimeConfig config = loadConfig();
        AiOcrConfig runtimeConfig = new AiOcrConfig();
        runtimeConfig.setEnabled(config.getEnabled());
        runtimeConfig.setProvider(config.getProvider());
        runtimeConfig.setBaseUrl(config.getBaseUrl());
        runtimeConfig.setApiKey(config.getApiKey());
        runtimeConfig.setModel(config.getModel());
        runtimeConfig.setTimeoutSeconds(config.getTimeoutSeconds());
        runtimeConfig.setMaxImageCount(config.getMaxImageCount());
        runtimeConfig.setMaxRetryCount(config.getMaxRetryCount());
        runtimeConfig.setQuotaCostPerRecognize(config.getQuotaCostPerRecognize());
        runtimeConfig.setPrompt(config.getPrompt());
        runtimeConfig.setRecordRawResponse(config.getRecordRawResponse());
        return runtimeConfig;
    }

    /**
     * 保存 AI 接口配置。
     *
     * @param bo 配置请求
     * @return 保存后的配置
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public AiConfigVo saveConfig(AiConfigBo bo) {
        AiRuntimeConfig oldConfig = loadConfig();
        AiRuntimeConfig config = mergeConfig(oldConfig, bo);
        validSaveConfig(config);
        saveValue(KEY_ENABLED, "西野序AI识别开关", String.valueOf(Boolean.TRUE.equals(config.getEnabled())));
        saveValue(KEY_PROVIDER, "西野序AI接口类型", config.getProvider());
        saveValue(KEY_BASE_URL, "西野序AI Base URL", config.getBaseUrl());
        saveValue(KEY_API_KEY, "西野序AI API Key", config.getApiKey());
        saveValue(KEY_MODEL, "西野序AI模型名称", config.getModel());
        saveValue(KEY_TIMEOUT_SECONDS, "西野序AI超时时间", String.valueOf(config.getTimeoutSeconds()));
        saveValue(KEY_MAX_IMAGE_COUNT, "西野序AI最大图片数量", String.valueOf(config.getMaxImageCount()));
        saveValue(KEY_MAX_RETRY_COUNT, "西野序AI最大重试次数", String.valueOf(config.getMaxRetryCount()));
        saveValue(KEY_QUOTA_COST, "西野序AI单次消耗额度", String.valueOf(config.getQuotaCostPerRecognize()));
        saveValue(KEY_PROMPT, "西野序AI默认Prompt", config.getPrompt());
        saveValue(KEY_RECORD_RAW_RESPONSE, "西野序AI记录原始响应", String.valueOf(Boolean.TRUE.equals(config.getRecordRawResponse())));
        return toVo(config, true);
    }

    /**
     * 测试 AI 接口连接。
     *
     * @param bo 可选临时配置
     * @return 测试结果
     */
    @Override
    public AiConfigTestVo testConnection(AiConfigBo bo) {
        AiRuntimeConfig config = mergeConfig(loadConfig(), bo);
        AiConfigTestVo vo = new AiConfigTestVo();
        vo.setModel(config.getModel());
        long start = System.currentTimeMillis();
        try {
            validConnectionConfig(config);
            String body = JsonUtils.toJsonString(buildTestRequest(config));
            HttpResponse response = HttpRequest.post(buildCompletionsUrl(config.getBaseUrl()))
                .header("Authorization", "Bearer " + config.getApiKey())
                .contentType(ContentType.JSON.getValue())
                .timeout(defaultValue(config.getTimeoutSeconds(), 60) * 1000)
                .body(body)
                .execute();
            vo.setLatencyMs(System.currentTimeMillis() - start);
            if (!response.isOk()) {
                vo.setSuccess(false);
                vo.setMessage("AI接口返回异常：" + response.getStatus() + "，" + buildResponseSummary(response));
                return vo;
            }
            String responseBody = response.body();
            if (!looksLikeJson(responseBody)) {
                vo.setSuccess(false);
                vo.setMessage("AI接口未返回JSON，可能是Base URL不正确或网关返回了HTML页面。" + buildResponseSummary(response));
                return vo;
            }
            ChatCompletionResponse chatResponse = JsonUtils.parseObject(responseBody, ChatCompletionResponse.class);
            if (chatResponse == null || chatResponse.getChoices() == null || chatResponse.getChoices().isEmpty()) {
                vo.setSuccess(false);
                vo.setMessage("AI接口响应内容为空");
                return vo;
            }
            vo.setSuccess(true);
            vo.setMessage("连接测试成功");
            return vo;
        } catch (Exception e) {
            vo.setLatencyMs(System.currentTimeMillis() - start);
            vo.setSuccess(false);
            vo.setMessage("连接测试失败：" + summarize(e.getMessage()));
            return vo;
        }
    }

    private AiRuntimeConfig loadConfig() {
        AiRuntimeConfig config = new AiRuntimeConfig();
        config.setEnabled(Boolean.parseBoolean(getValue(KEY_ENABLED, "false")));
        config.setProvider(getValue(KEY_PROVIDER, "newapi"));
        config.setBaseUrl(getValue(KEY_BASE_URL, ""));
        config.setApiKey(getValue(KEY_API_KEY, ""));
        config.setModel(getValue(KEY_MODEL, ""));
        config.setTimeoutSeconds(parseInt(getValue(KEY_TIMEOUT_SECONDS, "60"), 60));
        config.setMaxImageCount(parseInt(getValue(KEY_MAX_IMAGE_COUNT, "8"), 8));
        config.setMaxRetryCount(parseInt(getValue(KEY_MAX_RETRY_COUNT, "1"), 1));
        config.setQuotaCostPerRecognize(parseInt(getValue(KEY_QUOTA_COST, "1"), 1));
        config.setPrompt(getValue(KEY_PROMPT, DEFAULT_PROMPT.trim()));
        config.setRecordRawResponse(Boolean.parseBoolean(getValue(KEY_RECORD_RAW_RESPONSE, "false")));
        return config;
    }

    private AiRuntimeConfig mergeConfig(AiRuntimeConfig oldConfig, AiConfigBo bo) {
        AiRuntimeConfig config = copy(oldConfig);
        if (bo == null) {
            return config;
        }
        if (bo.getEnabled() != null) {
            config.setEnabled(bo.getEnabled());
        }
        if (StringUtils.isNotBlank(bo.getProvider())) {
            config.setProvider(bo.getProvider());
        }
        if (bo.getBaseUrl() != null) {
            config.setBaseUrl(bo.getBaseUrl().trim());
        }
        if (bo.getApiKey() != null && StringUtils.isNotBlank(bo.getApiKey()) && !isMaskedApiKey(bo.getApiKey())) {
            config.setApiKey(bo.getApiKey().trim());
        }
        if (bo.getModel() != null) {
            config.setModel(bo.getModel().trim());
        }
        if (bo.getTimeoutSeconds() != null) {
            config.setTimeoutSeconds(bo.getTimeoutSeconds());
        }
        if (bo.getMaxImageCount() != null) {
            config.setMaxImageCount(bo.getMaxImageCount());
        }
        if (bo.getMaxRetryCount() != null) {
            config.setMaxRetryCount(bo.getMaxRetryCount());
        }
        if (bo.getQuotaCostPerRecognize() != null) {
            config.setQuotaCostPerRecognize(bo.getQuotaCostPerRecognize());
        }
        if (bo.getPrompt() != null) {
            config.setPrompt(bo.getPrompt().trim());
        }
        if (bo.getRecordRawResponse() != null) {
            config.setRecordRawResponse(bo.getRecordRawResponse());
        }
        return config;
    }

    private AiRuntimeConfig copy(AiRuntimeConfig source) {
        AiRuntimeConfig config = new AiRuntimeConfig();
        config.setEnabled(source.getEnabled());
        config.setProvider(source.getProvider());
        config.setBaseUrl(source.getBaseUrl());
        config.setApiKey(source.getApiKey());
        config.setModel(source.getModel());
        config.setTimeoutSeconds(source.getTimeoutSeconds());
        config.setMaxImageCount(source.getMaxImageCount());
        config.setMaxRetryCount(source.getMaxRetryCount());
        config.setQuotaCostPerRecognize(source.getQuotaCostPerRecognize());
        config.setPrompt(source.getPrompt());
        config.setRecordRawResponse(source.getRecordRawResponse());
        return config;
    }

    private void validSaveConfig(AiRuntimeConfig config) {
        validConfigValue(KEY_PROVIDER, config.getProvider());
        validConfigValue(KEY_BASE_URL, config.getBaseUrl());
        validConfigValue(KEY_API_KEY, config.getApiKey());
        validConfigValue(KEY_MODEL, config.getModel());
        validConfigValue(KEY_PROMPT, config.getPrompt());
        if (config.getTimeoutSeconds() == null || config.getTimeoutSeconds() < 1 || config.getTimeoutSeconds() > 300) {
            throw new ServiceException("超时时间必须在1到300秒之间");
        }
        if (config.getMaxImageCount() == null || config.getMaxImageCount() < 1 || config.getMaxImageCount() > 20) {
            throw new ServiceException("最大图片数量必须在1到20之间");
        }
        if (config.getMaxRetryCount() == null || config.getMaxRetryCount() < 0 || config.getMaxRetryCount() > 5) {
            throw new ServiceException("最大重试次数必须在0到5之间");
        }
        if (config.getQuotaCostPerRecognize() == null || config.getQuotaCostPerRecognize() < 0 || config.getQuotaCostPerRecognize() > 999) {
            throw new ServiceException("单次识别消耗额度必须在0到999之间");
        }
    }

    private void validConnectionConfig(AiRuntimeConfig config) {
        if (StringUtils.isBlank(config.getBaseUrl())) {
            throw new ServiceException("API Base URL不能为空");
        }
        if (StringUtils.isBlank(config.getApiKey())) {
            throw new ServiceException("API Key不能为空");
        }
        if (StringUtils.isBlank(config.getModel())) {
            throw new ServiceException("模型名称不能为空");
        }
    }

    private void validConfigValue(String key, String value) {
        if (value != null && value.length() > SYS_CONFIG_VALUE_LIMIT) {
            throw new ServiceException("配置项 " + key + " 不能超过 " + SYS_CONFIG_VALUE_LIMIT + " 个字符");
        }
    }

    private Map<String, Object> buildTestRequest(AiRuntimeConfig config) {
        Map<String, Object> body = new HashMap<>();
        body.put("model", config.getModel());
        body.put("temperature", 0);
        body.put("response_format", Map.of("type", "json_object"));
        List<Map<String, Object>> messages = new ArrayList<>();
        messages.add(Map.of("role", "system", "content", "你是接口健康检查助手，只返回JSON。"));
        messages.add(Map.of("role", "user", "content", "请只返回 {\"ok\":true,\"service\":\"xiyo-ai\"}"));
        body.put("messages", messages);
        return body;
    }

    private String buildCompletionsUrl(String baseUrl) {
        String url = baseUrl.trim();
        if (url.endsWith(COMPLETIONS_PATH)) {
            return url;
        }
        while (url.endsWith("/")) {
            url = url.substring(0, url.length() - 1);
        }
        if (url.endsWith("/v1")) {
            return url + COMPLETIONS_PATH;
        }
        if (!url.contains("/v1")) {
            return url + V1_COMPLETIONS_PATH;
        }
        return url + COMPLETIONS_PATH;
    }

    private String getValue(String key, String defaultValue) {
        String value = CacheUtils.get(CacheNames.SYS_CONFIG, key);
        if (StringUtils.isNotBlank(value)) {
            return value;
        }
        SysConfig config = sysConfigMapper.lambda().eq(SysConfig::getConfigKey, key).one();
        if (config == null || config.getConfigValue() == null) {
            return defaultValue;
        }
        CacheUtils.put(CacheNames.SYS_CONFIG, key, config.getConfigValue());
        return config.getConfigValue();
    }

    private void saveValue(String key, String name, String value) {
        String safeValue = value == null ? "" : value;
        SysConfig config = sysConfigMapper.lambda().eq(SysConfig::getConfigKey, key).one();
        if (config == null) {
            config = new SysConfig();
            config.setConfigName(name);
            config.setConfigKey(key);
            config.setConfigValue(safeValue);
            config.setConfigType(CONFIG_TYPE_NO);
            config.setRemark("西野序AI接口配置");
            sysConfigMapper.insert(config);
        } else {
            config.setConfigName(name);
            config.setConfigValue(safeValue);
            config.setConfigType(CONFIG_TYPE_NO);
            sysConfigMapper.updateById(config);
        }
        CacheUtils.evict(CacheNames.SYS_CONFIG, key);
        CacheUtils.put(CacheNames.SYS_CONFIG, key, safeValue);
    }

    private AiConfigVo toVo(AiRuntimeConfig config, boolean maskApiKey) {
        AiConfigVo vo = new AiConfigVo();
        vo.setEnabled(config.getEnabled());
        vo.setProvider(config.getProvider());
        vo.setBaseUrl(config.getBaseUrl());
        vo.setApiKeyConfigured(StringUtils.isNotBlank(config.getApiKey()));
        vo.setApiKey(maskApiKey ? maskApiKey(config.getApiKey()) : config.getApiKey());
        vo.setModel(config.getModel());
        vo.setTimeoutSeconds(config.getTimeoutSeconds());
        vo.setMaxImageCount(config.getMaxImageCount());
        vo.setMaxRetryCount(config.getMaxRetryCount());
        vo.setQuotaCostPerRecognize(config.getQuotaCostPerRecognize());
        vo.setPrompt(config.getPrompt());
        vo.setRecordRawResponse(config.getRecordRawResponse());
        return vo;
    }

    private String maskApiKey(String apiKey) {
        if (StringUtils.isBlank(apiKey)) {
            return "";
        }
        if (apiKey.length() <= 8) {
            return MASK_VALUE;
        }
        return apiKey.substring(0, 4) + MASK_VALUE + apiKey.substring(apiKey.length() - 4);
    }

    private boolean isMaskedApiKey(String apiKey) {
        return StringUtils.contains(apiKey, MASK_VALUE) || StringUtils.equals(apiKey, maskApiKey(apiKey));
    }

    private int parseInt(String value, int defaultValue) {
        try {
            return Integer.parseInt(value);
        } catch (Exception e) {
            return defaultValue;
        }
    }

    private int defaultValue(Integer value, int defaultValue) {
        return value == null ? defaultValue : value;
    }

    private String summarize(String text) {
        if (StringUtils.isBlank(text)) {
            return "";
        }
        String value = text.replaceAll("\\s+", " ").trim();
        return value.length() > 180 ? value.substring(0, 180) : value;
    }

    private boolean looksLikeJson(String text) {
        if (StringUtils.isBlank(text)) {
            return false;
        }
        String value = text.trim();
        return value.startsWith("{") || value.startsWith("[");
    }

    private String buildResponseSummary(HttpResponse response) {
        String contentType = response.header("Content-Type");
        StringBuilder message = new StringBuilder();
        if (StringUtils.isNotBlank(contentType)) {
            message.append("Content-Type=").append(contentType).append("，");
        }
        message.append("响应摘要：").append(summarize(stripHtml(response.body())));
        return message.toString();
    }

    private String stripHtml(String text) {
        if (StringUtils.isBlank(text)) {
            return "";
        }
        return text.replaceAll("(?is)<script.*?</script>", " ")
            .replaceAll("(?is)<style.*?</style>", " ")
            .replaceAll("(?s)<[^>]*>", " ")
            .replace("&nbsp;", " ")
            .replace("&lt;", "<")
            .replace("&gt;", ">")
            .replace("&amp;", "&");
    }

    @Data
    private static class AiRuntimeConfig {
        private Boolean enabled;
        private String provider;
        private String baseUrl;
        private String apiKey;
        private String model;
        private Integer timeoutSeconds;
        private Integer maxImageCount;
        private Integer maxRetryCount;
        private Integer quotaCostPerRecognize;
        private String prompt;
        private Boolean recordRawResponse;
    }

    @Data
    private static class ChatCompletionResponse {
        private List<Choice> choices;
    }

    @Data
    private static class Choice {
        private Message message;
    }

    @Data
    private static class Message {
        private String content;
    }

}
