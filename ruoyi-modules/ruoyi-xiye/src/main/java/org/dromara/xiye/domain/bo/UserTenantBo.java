package org.dromara.xiye.domain.bo;

import io.github.linpeilie.annotations.AutoMapper;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import org.dromara.common.core.validate.AddGroup;
import org.dromara.xiye.domain.UserTenant;

import java.io.Serial;
import java.io.Serializable;

/**
 * 西野序用户商户门店绑定业务对象 xiyo_user_tenant
 *
 * @author Xiyo
 */
@Data
@AutoMapper(target = UserTenant.class, reverseConvertGenerate = false)
public class UserTenantBo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    private Long bindId;

    @NotNull(message = "系统用户ID不能为空", groups = {AddGroup.class})
    private Long userId;

    @NotBlank(message = "租户ID/商户ID不能为空", groups = {AddGroup.class})
    private String tenantId;

    private Long storeId;

    @NotBlank(message = "员工角色不能为空", groups = {AddGroup.class})
    private String staffRole;

    private String isOwner;

    private String status;

    private String remark;

}
