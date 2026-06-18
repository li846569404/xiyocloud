package org.dromara.xiye.domain.vo;

import lombok.Data;

import java.io.Serial;
import java.io.Serializable;

/**
 * 西野序平台 AI 接口连接测试响应对象。
 *
 * @author Xiyo
 */
@Data
public class AiConfigTestVo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 是否测试成功。
     */
    private Boolean success;

    /**
     * 测试信息。
     */
    private String message;

    /**
     * 模型名称。
     */
    private String model;

    /**
     * 接口耗时，毫秒。
     */
    private Long latencyMs;

}
