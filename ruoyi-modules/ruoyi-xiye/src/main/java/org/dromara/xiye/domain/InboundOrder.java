package org.dromara.xiye.domain;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.dromara.common.mybatis.core.domain.BaseEntity;

import java.io.Serial;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 西野序入库单对象 xiyo_inbound_order
 *
 * @author Xiyo
 * @date 2026-06-16
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("xiyo_inbound_order")
public class InboundOrder extends BaseEntity {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 入库单ID
     */
    @TableId(value = "inbound_id")
    private Long inboundId;

    /**
     * 租户ID/商户ID
     */
    private String tenantId;

    /**
     * 门店ID
     */
    private Long storeId;

    /**
     * 入库单号
     */
    private String inboundNo;

    /**
     * 来源类型
     */
    private String sourceType;

    /**
     * 来源AI识别任务ID
     */
    private Long sourceTaskId;

    /**
     * 状态
     */
    private String status;

    /**
     * 入库总件数
     */
    private Integer totalQty;

    /**
     * 入库成本总额
     */
    private BigDecimal totalCostAmount;

    /**
     * 操作人ID
     */
    private Long operatorId;

    /**
     * 确认时间
     */
    private LocalDateTime confirmTime;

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
