package org.dromara.xiye.domain.vo;

import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 平台商户权益视图对象
 *
 * @author Xiyo
 */
@Data
public class PlatformEntitlementVo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    private String tenantId;
    private String merchantName;
    private String packageCode;
    private String packageName;
    private LocalDateTime startTime;
    private LocalDateTime expireTime;
    private Integer storeLimit;
    private Integer usedStoreCount;
    private Integer staffLimit;
    private Integer usedStaffCount;
    private Integer goodsLimit;
    private Integer aiTotalQuota;
    private Integer aiUsedQuota;
    private Integer aiRemainQuota;
    private Integer labelPrintLimit;
    private String featureConfig;
    private String status;
    private String remark;

}
