package org.dromara.xiye.config.properties;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * 西野序 AI OCR 配置。
 *
 * @author Xiyo
 */
@Data
@Component
@ConfigurationProperties(prefix = "xiyo.ai")
public class AiOcrProperties {

    /**
     * 是否启用 AI OCR。
     */
    private Boolean enabled = false;

    /**
     * AI 服务提供方，例如 newapi。
     */
    private String provider = "newapi";

    /**
     * OpenAI-Compatible 服务地址，不允许硬编码。
     */
    private String baseUrl;

    /**
     * API Key，不允许硬编码。
     */
    private String apiKey;

    /**
     * 视觉模型名称。
     */
    private String model;

    /**
     * 请求超时时间，单位秒。
     */
    private Integer timeoutSeconds = 60;

    /**
     * 单次任务最大图片数量。
     */
    private Integer maxImageCount = 8;

    /**
     * 最大重试次数。
     */
    private Integer maxRetryCount = 1;

}
