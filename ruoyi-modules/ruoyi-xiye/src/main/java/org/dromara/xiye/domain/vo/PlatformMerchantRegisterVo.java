package org.dromara.xiye.domain.vo;

import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 平台商户注册开通返回对象。
 *
 * @author Xiyo
 */
@Data
public class PlatformMerchantRegisterVo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    private String tenantId;

    private String merchantName;

    private Long ownerUserId;

    private String ownerUsername;

    private Long defaultStoreId;

    private String defaultStoreName;

    private String packageName;

    private LocalDateTime expireTime;

    private String status;

}
