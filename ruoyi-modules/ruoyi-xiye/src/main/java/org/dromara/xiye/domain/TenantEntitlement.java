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
 * 西野序商户权益快照对象 xiyo_tenant_entitlement
 *
 * @author Xiyo
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("xiyo_tenant_entitlement")
public class TenantEntitlement extends BaseEntity {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 权益ID
     */
    @TableId(value = "entitlement_id")
    private Long entitlementId;

    /**
     * 租户ID/商户ID
     */
    private String tenantId;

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
     * 门店数量上限
     */
    private Integer storeLimit;

    /**
     * 员工数量上限
     */
    private Integer staffLimit;

    /**
     * AI识别总额度
     */
    private Integer aiQuotaTotal;

    /**
     * AI识别已用额度
     */
    private Integer aiQuotaUsed;

    /**
     * 标签打印额度（-1不限）
     */
    private Integer labelPrintQuota;

    /**
     * 商品数量上限（-1不限）
     */
    private Integer goodsLimit;

    /**
     * AI入库开关
     */
    private String aiInboundEnabled;

    /**
     * 标签打印开关
     */
    private String labelPrintEnabled;

    /**
     * 扫码收银开关
     */
    private String cashierEnabled;

    /**
     * 盘点管理开关
     */
    private String stockCheckEnabled;

    /**
     * 多门店开关
     */
    private String multiStoreEnabled;

    /**
     * 员工权限开关
     */
    private String staffPermissionEnabled;

    /**
     * 高级报表开关
     */
    private String advancedReportEnabled;

    /**
     * 数据导出开关
     */
    private String dataExportEnabled;

    /**
     * 打印助手开关
     */
    private String printHelperEnabled;

    /**
     * 权益状态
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
