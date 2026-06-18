package org.dromara.xiye.domain.vo;

import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 商户端员工视图对象。
 *
 * @author Xiyo
 */
@Data
public class MerchantStaffVo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    private Long userId;

    private Long bindId;

    private String userName;

    private String nickName;

    private String phoneNumber;

    private Long storeId;

    private String storeName;

    private String staffRole;

    private String staffRoleName;

    private String isOwner;

    private String status;

    private LocalDateTime lastLoginTime;

    private String remark;

}

