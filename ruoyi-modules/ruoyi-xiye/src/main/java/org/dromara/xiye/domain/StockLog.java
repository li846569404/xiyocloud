package org.dromara.xiye.domain;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.dromara.common.mybatis.core.domain.BaseEntity;

import java.io.Serial;

/**
 * 西野序库存流水对象 xiyo_stock_log
 *
 * @author Xiyo
 * @date 2026-06-16
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("xiyo_stock_log")
public class StockLog extends BaseEntity {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 库存流水ID
     */
    @TableId(value = "log_id")
    private Long logId;

    /**
     * 租户ID/商户ID
     */
    private String tenantId;

    /**
     * 门店ID
     */
    private Long storeId;

    /**
     * SKU ID
     */
    private Long skuId;

    /**
     * 流水类型
     */
    private String flowType;

    /**
     * 业务类型
     */
    private String bizType;

    /**
     * 关联业务ID
     */
    private Long bizId;

    /**
     * 关联业务单号
     */
    private String bizNo;

    /**
     * 变动前库存
     */
    private Integer beforeQty;

    /**
     * 变动数量
     */
    private Integer changeQty;

    /**
     * 变动后库存
     */
    private Integer afterQty;

    /**
     * 操作人ID
     */
    private Long operatorId;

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
