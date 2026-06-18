package org.dromara.xiye.domain.bo;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;

/**
 * 西野序平台 AI 接口配置请求对象。
 *
 * @author Xiyo
 */
@Data
public class AiConfigBo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 是否启用 AI 识别。
     */
    private Boolean enabled;

    /**
     * 接口类型：newapi / openai-compatible。
     */
    private String provider;

    /**
     * API Base URL。
     */
    private String baseUrl;

    /**
     * API Key。为空或脱敏值时保留原值。
     */
    private String apiKey;

    /**
     * 模型名称。
     */
    private String model;

    /**
     * 超时时间，单位秒。
     */
    @Min(value = 1, message = "超时时间不能小于1秒")
    @Max(value = 300, message = "超时时间不能超过300秒")
    private Integer timeoutSeconds;

    /**
     * 单次任务最大图片数。
     */
    @Min(value = 1, message = "最大图片数量不能小于1")
    @Max(value = 20, message = "最大图片数量不能超过20")
    private Integer maxImageCount;

    /**
     * 最大重试次数。
     */
    @Min(value = 0, message = "最大重试次数不能小于0")
    @Max(value = 5, message = "最大重试次数不能超过5")
    private Integer maxRetryCount;

    /**
     * 单次识别消耗额度。
     */
    @Min(value = 0, message = "单次识别消耗额度不能小于0")
    @Max(value = 999, message = "单次识别消耗额度不能超过999")
    private Integer quotaCostPerRecognize;

    /**
     * 默认 Prompt。
     */
    private String prompt;

    /**
     * 是否记录原始响应。
     */
    private Boolean recordRawResponse;

}
