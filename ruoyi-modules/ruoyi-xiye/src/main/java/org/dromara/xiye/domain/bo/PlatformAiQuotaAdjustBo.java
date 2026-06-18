package org.dromara.xiye.domain.bo;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;

/**
 * 平台AI额度调整对象
 *
 * @author Xiyo
 */
@Data
public class PlatformAiQuotaAdjustBo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @NotNull(message = "调整数量不能为空")
    @Min(value = 1, message = "调整数量必须大于0")
    private Integer amount;

    private String remark;

}
