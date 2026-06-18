package org.dromara.xiye.domain.bo;

import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 平台商户列表查询对象。
 *
 * @author Xiyo
 */
@Data
public class PlatformMerchantQueryBo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 商户名称。
     */
    private String merchantName;

    /**
     * 联系人。
     */
    private String contactName;

    /**
     * 联系手机号。
     */
    private String contactPhone;

    /**
     * 老板登录账号。
     */
    private String ownerUsername;

    /**
     * 套餐编码。
     */
    private String packageCode;

    /**
     * 商户状态。
     */
    private String status;

    /**
     * 到期状态：valid / expiring / expired。
     */
    private String expireStatus;

    /**
     * 创建开始时间。
     */
    private LocalDateTime beginTime;

    /**
     * 创建结束时间。
     */
    private LocalDateTime endTime;

}
