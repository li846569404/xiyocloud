package org.dromara.xiye.domain.vo;

import io.github.linpeilie.annotations.AutoMapper;
import lombok.Data;
import org.dromara.xiye.domain.TenantProfile;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 西野序商户档案视图对象 xiyo_tenant_profile
 *
 * @author Xiyo
 */
@Data
@AutoMapper(target = TenantProfile.class)
public class TenantProfileVo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    private Long profileId;

    private String tenantId;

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
