package org.dromara.xiye.domain;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.dromara.common.mybatis.core.domain.BaseEntity;

import java.io.Serial;

/**
 * 西野序用户商户门店绑定对象 xiyo_user_tenant
 *
 * @author Xiyo
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("xiyo_user_tenant")
public class UserTenant extends BaseEntity {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 绑定ID
     */
    @TableId(value = "bind_id")
    private Long bindId;

    /**
     * 系统用户ID
     */
    private Long userId;

    /**
     * 租户ID/商户ID
     */
    private String tenantId;

    /**
     * 所属门店ID
     */
    private Long storeId;

    /**
     * 员工角色
     */
    private String staffRole;

    /**
     * 是否老板（Y是 N否）
     */
    private String isOwner;

    /**
     * 绑定状态
     */
    private String status;

    /**
     * 备注
     */
    private String remark;

    /**
     * 删除标志（0代表存在 1代表删除）
     */
    @TableLogic
    private String delFlag;

}
