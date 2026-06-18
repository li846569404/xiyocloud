package org.dromara.xiye.domain.bo;

import io.github.linpeilie.annotations.AutoMapper;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import org.dromara.common.core.validate.AddGroup;
import org.dromara.common.core.validate.EditGroup;
import org.dromara.xiye.domain.InboundOrder;

import java.io.Serial;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 西野序入库单业务对象 xiyo_inbound_order
 *
 * @author Xiyo
 * @date 2026-06-16
 */
@Data
@AutoMapper(target = InboundOrder.class, reverseConvertGenerate = false)
public class InboundOrderBo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 入库单ID
     */
    @NotNull(message = "入库单ID不能为空", groups = {EditGroup.class})
    private Long inboundId;

    /**
     * 租户ID/商户ID
     */
    @NotBlank(message = "租户ID/商户ID不能为空", groups = {AddGroup.class, EditGroup.class})
    private String tenantId;

    /**
     * 门店ID
     */
    @NotNull(message = "门店ID不能为空", groups = {AddGroup.class, EditGroup.class})
    private Long storeId;

    /**
     * 入库单号
     */
    @NotBlank(message = "入库单号不能为空", groups = {AddGroup.class, EditGroup.class})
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

}
