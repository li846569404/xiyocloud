package org.dromara.xiye.ai.domain;

import lombok.Data;

import java.io.Serial;
import java.io.Serializable;

/**
 * AI OCR 运行时配置。
 *
 * @author Xiyo
 */
@Data
public class AiOcrConfig implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 是否启用 AI 识别。
     */
    private Boolean enabled;

    /**
     * 接口类型。
     */
    private String provider;

    /**
     * OpenAI-Compatible Base URL。
     */
    private String baseUrl;

    /**
     * API Key，仅后端内部使用，不返回前端。
     */
    private String apiKey;

    /**
     * 模型名称。
     */
    private String model;

    /**
     * 请求超时时间，单位秒。
     */
    private Integer timeoutSeconds;

    /**
     * 最大图片数量。
     */
    private Integer maxImageCount;

    /**
     * 最大重试次数。
     */
    private Integer maxRetryCount;

    /**
     * 单次识别消耗额度。
     */
    private Integer quotaCostPerRecognize;

    /**
     * 默认识别 Prompt。
     */
    private String prompt;

    /**
     * 是否记录原始响应。
     */
    private Boolean recordRawResponse;

}
