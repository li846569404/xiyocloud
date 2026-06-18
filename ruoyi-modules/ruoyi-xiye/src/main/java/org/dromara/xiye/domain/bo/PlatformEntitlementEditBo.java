package org.dromara.xiye.domain.bo;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 平台商户权益调整对象
 *
 * @author Xiyo
 */
@Data
public class PlatformEntitlementEditBo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    private String packageCode;
    private String packageName;
    private LocalDateTime expireTime;
    @Min(value = 0, message = "门店上限不能小于0")
    private Integer storeLimit;
    @Min(value = 0, message = "员工上限不能小于0")
    private Integer staffLimit;
    private Integer goodsLimit;
    @Min(value = 0, message = "AI总额度不能小于0")
    private Integer aiTotalQuota;
    private Integer labelPrintLimit;
    private String featureConfig;
    private String status;
    @NotBlank(message = "调整原因不能为空")
    private String remark;

}
