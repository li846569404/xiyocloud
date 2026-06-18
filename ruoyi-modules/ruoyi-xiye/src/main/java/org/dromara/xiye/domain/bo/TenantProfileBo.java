package org.dromara.xiye.domain.bo;

import io.github.linpeilie.annotations.AutoMapper;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;
import org.dromara.common.core.validate.AddGroup;
import org.dromara.xiye.domain.TenantProfile;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 西野序商户档案业务对象 xiyo_tenant_profile
 *
 * @author Xiyo
 */
@Data
@AutoMapper(target = TenantProfile.class, reverseConvertGenerate = false)
public class TenantProfileBo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    private Long profileId;

    @NotBlank(message = "租户ID/商户ID不能为空", groups = {AddGroup.class})
    private String tenantId;

    @NotBlank(message = "商户名称不能为空", groups = {AddGroup.class})
    private String merchantName;

    private String contactName;

    private String contactPhone;

    private Long ownerUserId;

    private Long defaultStoreId;

    private String packageCode;

    private String packageName;

    private LocalDateTime expireTime;

    private String status;

    private String remark;

}
