package org.dromara.xiye.ai;

import cn.hutool.http.ContentType;
import cn.hutool.http.HttpRequest;
import cn.hutool.http.HttpResponse;
import lombok.Data;
import org.dromara.common.core.exception.ServiceException;
import org.dromara.common.core.utils.StringUtils;
import org.dromara.common.json.utils.JsonUtils;
import org.dromara.xiye.ai.domain.AiOcrConfig;
import org.dromara.xiye.ai.domain.AiOcrResult;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * NewAPI / OpenAI-Compatible AI OCR 客户端。
 *
 * @author Xiyo
 */
@Component
public class NewApiAiOcrClient implements AiOcrClient {

    private static final String COMPLETIONS_PATH = "/chat/completions";
    private static final String V1_COMPLETIONS_PATH = "/v1/chat/completions";

    private static final String SYSTEM_PROMPT = """
        你是“西野序 · 衣令”的服装入库 OCR 助手。请识别服装店进货单、聊天截图、Excel 截图、吊牌照片中的商品信息。
        你必须只返回 JSON 对象，不要返回 Markdown、解释文字或代码块。
        JSON 格式必须为：
        {
          "items": [
            {
              "goodsName": "商品名称或 null",
              "styleNo": "款号/货号或 null",
              "colorName": "颜色或 null",
              "sizeName": "尺码或 null",
              "qty": 数字或 null,
              "costPrice": 数字或 null,
              "salePrice": 数字或 null,
              "tagPrice": 数字或 null,
              "confidence": 0到1之间的数字,
              "confidenceJson": {
                "goodsName": 0到1之间的数字,
                "styleNo": 0到1之间的数字,
                "colorName": 0到1之间的数字,
                "sizeName": 0到1之间的数字,
                "qty": 0到1之间的数字,
                "costPrice": 0到1之间的数字,
                "salePrice": 0到1之间的数字,
                "tagPrice": 0到1之间的数字
              },
              "remark": "来源备注或 null"
            }
          ]
        }
        无法识别的字段返回 null。价格和数量必须是数字，不能带货币符号或单位。confidence 范围必须是 0 到 1。
        """;

    /**
     * 识别图片中的服装入库信息。
     *
     * @param config AI OCR运行时配置
     * @param imageUrls 图片 URL 列表
     * @return 结构化识别结果
     */
    @Override
    public AiOcrResult recognize(AiOcrConfig config, List<String> imageUrls) {
        validConfig(config);
        if (imageUrls == null || imageUrls.isEmpty()) {
            throw new ServiceException("识别图片不能为空");
        }
        int maxRetryCount = Math.max(defaultValue(config.getMaxRetryCount(), 0), 0);
        ServiceException lastException = null;
        for (int i = 0; i <= maxRetryCount; i++) {
            try {
                return doRecognize(config, imageUrls);
            } catch (ServiceException e) {
                lastException = e;
            } catch (Exception e) {
                lastException = new ServiceException("AI OCR调用失败：" + e.getMessage());
            }
        }
        throw lastException == null ? new ServiceException("AI OCR调用失败") : lastException;
    }

    private AiOcrResult doRecognize(AiOcrConfig config, List<String> imageUrls) {
        String requestBody = JsonUtils.toJsonString(buildRequestBody(config, imageUrls));
        HttpResponse response = HttpRequest.post(buildCompletionsUrl(config.getBaseUrl()))
            .header("Authorization", "Bearer " + config.getApiKey())
            .contentType(ContentType.JSON.getValue())
            .timeout(defaultValue(config.getTimeoutSeconds(), 60) * 1000)
            .body(requestBody)
            .execute();
        String responseBody = response.body();
        if (!response.isOk()) {
            throw new ServiceException("AI OCR接口返回异常：" + response.getStatus() + "，" + summarize(responseBody));
        }
        ChatCompletionResponse chatResponse;
        try {
            chatResponse = JsonUtils.parseObject(extractJson(responseBody), ChatCompletionResponse.class);
        } catch (Exception e) {
            throw new ServiceException("AI OCR接口响应解析失败：" + summarize(responseBody));
        }
        String content = getFirstContent(chatResponse);
        AiOcrResult result = parseOcrResult(content);
        if (result == null) {
            throw new ServiceException("AI返回JSON为空：" + summarize(content));
        }
        result.setRawText(summarize(content));
        if (result.getItems() == null) {
            result.setItems(new ArrayList<>());
        }
        if (result.getWarnings() == null) {
            result.setWarnings(new ArrayList<>());
        }
        return result;
    }

    private AiOcrResult parseOcrResult(String content) {
        String json = extractJson(content);
        try {
            if (json.trim().startsWith("[")) {
                AiOcrResult result = new AiOcrResult();
                result.setItems(JsonUtils.parseArray(json, org.dromara.xiye.ai.domain.AiOcrItem.class));
                result.setWarnings(new ArrayList<>());
                return result;
            }
            return JsonUtils.parseObject(json, AiOcrResult.class);
        } catch (Exception e) {
            throw new ServiceException("AI返回JSON解析失败：" + summarize(content));
        }
    }

    private Map<String, Object> buildRequestBody(AiOcrConfig config, List<String> imageUrls) {
        Map<String, Object> body = new HashMap<>();
        body.put("model", config.getModel());
        body.put("temperature", 0);
        body.put("response_format", Map.of("type", "json_object"));

        List<Map<String, Object>> messages = new ArrayList<>();
        messages.add(Map.of("role", "system", "content", StringUtils.blankToDefault(config.getPrompt(), SYSTEM_PROMPT)));

        List<Map<String, Object>> userContent = new ArrayList<>();
        userContent.add(Map.of("type", "text", "text", "请识别这些图片，按系统要求返回严格 JSON。"));
        imageUrls.forEach(url -> userContent.add(Map.of(
            "type", "image_url",
            "image_url", Map.of("url", url)
        )));
        messages.add(Map.of("role", "user", "content", userContent));
        body.put("messages", messages);
        return body;
    }

    private String getFirstContent(ChatCompletionResponse response) {
        if (response == null || response.getChoices() == null || response.getChoices().isEmpty()
            || response.getChoices().getFirst().getMessage() == null
            || StringUtils.isBlank(response.getChoices().getFirst().getMessage().getContent())) {
            throw new ServiceException("AI OCR接口响应内容为空");
        }
        return response.getChoices().getFirst().getMessage().getContent();
    }

    private String extractJson(String content) {
        if (StringUtils.isBlank(content)) {
            throw new ServiceException("AI返回内容为空");
        }
        String trimmed = content.trim();
        if (trimmed.startsWith("[") && trimmed.endsWith("]")) {
            return trimmed;
        }
        int start = trimmed.indexOf('{');
        int end = trimmed.lastIndexOf('}');
        if (start < 0 || end <= start) {
            throw new ServiceException("AI返回非JSON内容：" + summarize(content));
        }
        return trimmed.substring(start, end + 1);
    }

    private String buildCompletionsUrl(String baseUrlValue) {
        String baseUrl = baseUrlValue.trim();
        if (baseUrl.endsWith(COMPLETIONS_PATH)) {
            return baseUrl;
        }
        while (baseUrl.endsWith("/")) {
            baseUrl = baseUrl.substring(0, baseUrl.length() - 1);
        }
        if (baseUrl.endsWith("/v1")) {
            return baseUrl + COMPLETIONS_PATH;
        }
        if (!baseUrl.contains("/v1")) {
            return baseUrl + V1_COMPLETIONS_PATH;
        }
        return baseUrl + COMPLETIONS_PATH;
    }

    private void validConfig(AiOcrConfig config) {
        if (config == null) {
            throw new ServiceException("AI OCR配置不能为空");
        }
        if (!Boolean.TRUE.equals(config.getEnabled())) {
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
    }

    private int defaultValue(Integer value, int defaultValue) {
        return value == null ? defaultValue : value;
    }

    private String summarize(String text) {
        if (StringUtils.isBlank(text)) {
            return "";
        }
        String value = text.replaceAll("\\s+", " ").trim();
        return value.length() > 200 ? value.substring(0, 200) : value;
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
