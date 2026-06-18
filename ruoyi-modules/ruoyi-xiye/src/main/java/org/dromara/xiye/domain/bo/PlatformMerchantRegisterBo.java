package org.dromara.xiye.domain.bo;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 平台商户注册开通请求对象。
 *
 * @author Xiyo
 */
@Data
public class PlatformMerchantRegisterBo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @NotBlank(message = "商户名称不能为空")
    private String merchantName;

    @NotBlank(message = "联系人不能为空")
    private String contactName;

    @NotBlank(message = "手机号不能为空")
    private String contactPhone;

    @NotBlank(message = "老板登录账号不能为空")
    private String ownerUsername;

    @NotBlank(message = "初始密码不能为空")
    private String ownerPassword;

    @NotBlank(message = "默认门店名称不能为空")
    private String defaultStoreName;

    private String defaultStoreAddress;

    private String packageCode;

    private String packageName;

    @NotNull(message = "到期时间不能为空")
    private LocalDateTime expireTime;

    @Min(value = 1, message = "门店上限必须大于0")
    private Integer storeLimit;

    @Min(value = 1, message = "员工上限必须大于0")
    private Integer staffLimit;

    @Min(value = 0, message = "AI额度不能小于0")
    private Integer aiQuota;

    private String status;

    private String remark;

}
