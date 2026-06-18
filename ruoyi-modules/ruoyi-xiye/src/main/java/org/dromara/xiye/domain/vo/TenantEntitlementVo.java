package org.dromara.xiye.domain.vo;

import io.github.linpeilie.annotations.AutoMapper;
import lombok.Data;
import org.dromara.xiye.domain.TenantEntitlement;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 西野序商户权益快照视图对象 xiyo_tenant_entitlement
 *
 * @author Xiyo
 */
@Data
@AutoMapper(target = TenantEntitlement.class)
public class TenantEntitlementVo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    private Long entitlementId;

    private String tenantId;

    private String packageCode;

    private String packageName;

    private LocalDateTime expireTime;

    private Integer storeLimit;

    private Integer staffLimit;

    private Integer aiQuotaTotal;

    private Integer aiQuotaUsed;

    private Integer labelPrintQuota;

    private Integer goodsLimit;

    private String aiInboundEnabled;

    private String labelPrintEnabled;

    private String cashierEnabled;

    private String stockCheckEnabled;

    private String multiStoreEnabled;

    private String staffPermissionEnabled;

    private String advancedReportEnabled;

    private String dataExportEnabled;

    private String printHelperEnabled;

    private String status;

    private String remark;

}
