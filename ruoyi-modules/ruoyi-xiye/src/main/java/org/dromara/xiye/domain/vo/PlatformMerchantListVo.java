package org.dromara.xiye.domain.vo;

import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 平台商户列表返回对象。
 *
 * @author Xiyo
 */
@Data
public class PlatformMerchantListVo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    private Long id;

    private String tenantId;

    private String merchantName;

    private String contactName;

    private String contactPhone;

    private Long ownerUserId;

    private String ownerUsername;

    private Long defaultStoreId;

    private String defaultStoreName;

    private String packageCode;

    private String packageName;

    private LocalDateTime expireTime;

    private Integer storeLimit;

    private Integer usedStoreCount;

    private Integer staffLimit;

    private Integer usedStaffCount;

    private Integer aiQuota;

    private Integer aiUsedQuota;

    private Integer aiRemainQuota;

    private String status;

    private LocalDateTime createTime;

    private String remark;

}
