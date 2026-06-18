package org.dromara.xiye.domain.bo;

import lombok.Data;

import java.io.Serial;
import java.io.Serializable;

/**
 * 商户端员工查询对象。
 *
 * @author Xiyo
 */
@Data
public class MerchantStaffQueryBo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 姓名、手机号或登录账号
     */
    private String keyword;

    /**
     * 门店ID
     */
    private Long storeId;

    /**
     * 员工角色
     */
    private String staffRole;

    /**
     * 状态
     */
    private String status;

}

