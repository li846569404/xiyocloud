package org.dromara.xiye.domain.vo;

import lombok.Data;

import java.io.Serial;
import java.io.Serializable;

/**
 * 西野序平台 AI 接口配置响应对象。
 *
 * @author Xiyo
 */
@Data
public class AiConfigVo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    private Boolean enabled;
    private String provider;
    private String baseUrl;
    private String apiKey;
    private Boolean apiKeyConfigured;
    private String model;
    private Integer timeoutSeconds;
    private Integer maxImageCount;
    private Integer maxRetryCount;
    private Integer quotaCostPerRecognize;
    private String prompt;
    private Boolean recordRawResponse;

}
