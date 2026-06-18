package org.dromara.xiye.domain;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.dromara.common.mybatis.core.domain.BaseEntity;

import java.io.Serial;
import java.time.LocalDateTime;

/**
 * 西野序商户档案对象 xiyo_tenant_profile
 *
 * @author Xiyo
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("xiyo_tenant_profile")
public class TenantProfile extends BaseEntity {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 商户档案ID
     */
    @TableId(value = "profile_id")
    private Long profileId;

    /**
     * 租户ID/商户ID
     */
    private String tenantId;

    /**
     * 商户名称
     */
    private String merchantName;

    /**
     * 联系人
     */
    private String contactName;

    /**
     * 联系电话
     */
    private String contactPhone;

    /**
     * 老板用户ID
     */
    private Long ownerUserId;

    /**
     * 默认门店ID
     */
    private Long defaultStoreId;

    /**
     * 套餐编码
     */
    private String packageCode;

    /**
     * 套餐名称
     */
    private String packageName;

    /**
     * 到期时间
     */
    private LocalDateTime expireTime;

    /**
     * 状态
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
