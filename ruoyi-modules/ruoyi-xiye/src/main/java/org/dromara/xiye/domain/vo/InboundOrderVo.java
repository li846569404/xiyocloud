package org.dromara.xiye.domain.vo;

import io.github.linpeilie.annotations.AutoMapper;
import lombok.Data;
import org.apache.fesod.sheet.annotation.ExcelIgnoreUnannotated;
import org.apache.fesod.sheet.annotation.ExcelProperty;
import org.dromara.xiye.domain.InboundOrder;

import java.io.Serial;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 西野序入库单视图对象 xiyo_inbound_order
 *
 * @author Xiyo
 * @date 2026-06-16
 */
@Data
@ExcelIgnoreUnannotated
@AutoMapper(target = InboundOrder.class)
public class InboundOrderVo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 入库单ID
     */
    @ExcelProperty(value = "入库单ID")
    private Long inboundId;

    /**
     * 租户ID/商户ID
     */
    @ExcelProperty(value = "租户ID/商户ID")
    private String tenantId;

    /**
     * 门店ID
     */
    @ExcelProperty(value = "门店ID")
    private Long storeId;

    /**
     * 入库单号
     */
    @ExcelProperty(value = "入库单号")
    private String inboundNo;

    /**
     * 来源类型
     */
    @ExcelProperty(value = "来源类型")
    private String sourceType;

    /**
     * 来源AI识别任务ID
     */
    @ExcelProperty(value = "来源AI识别任务ID")
    private Long sourceTaskId;

    /**
     * 状态
     */
    @ExcelProperty(value = "状态")
    private String status;

    /**
     * 入库总件数
     */
    @ExcelProperty(value = "入库总件数")
    private Integer totalQty;

    /**
     * 入库成本总额
     */
    @ExcelProperty(value = "入库成本总额")
    private BigDecimal totalCostAmount;

    /**
     * 操作人ID
     */
    @ExcelProperty(value = "操作人ID")
    private Long operatorId;

    /**
     * 确认时间
     */
    @ExcelProperty(value = "确认时间")
    private LocalDateTime confirmTime;

    /**
     * 备注
     */
    @ExcelProperty(value = "备注")
    private String remark;

}
