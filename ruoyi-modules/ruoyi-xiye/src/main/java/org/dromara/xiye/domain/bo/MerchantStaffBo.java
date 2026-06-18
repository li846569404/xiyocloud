package org.dromara.xiye.domain.bo;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;

/**
 * 商户端员工保存对象。
 *
 * @author Xiyo
 */
@Data
public class MerchantStaffBo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 绑定门店ID
     */
    @NotNull(message = "所属门店不能为空")
    private Long storeId;

    /**
     * 员工姓名
     */
    @NotBlank(message = "员工姓名不能为空")
    private String nickName;

    /**
     * 手机号
     */
    private String phoneNumber;

    /**
     * 登录账号
     */
    @NotBlank(message = "登录账号不能为空")
    private String userName;

    /**
     * 初始密码
     */
    private String password;

    /**
     * 员工角色
     */
    @NotBlank(message = "员工角色不能为空")
    private String staffRole;

    /**
     * 状态
     */
    private String status;

    /**
     * 备注
     */
    private String remark;

}

