package org.dromara.xiye.domain.vo;

import io.github.linpeilie.annotations.AutoMapper;
import lombok.Data;
import org.dromara.xiye.domain.UserTenant;

import java.io.Serial;
import java.io.Serializable;

/**
 * 西野序用户商户门店绑定视图对象 xiyo_user_tenant
 *
 * @author Xiyo
 */
@Data
@AutoMapper(target = UserTenant.class)
public class UserTenantVo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    private Long bindId;

    private Long userId;

    private String tenantId;

    private Long storeId;

    private String staffRole;

    private String isOwner;

    private String status;

    private String remark;

}
