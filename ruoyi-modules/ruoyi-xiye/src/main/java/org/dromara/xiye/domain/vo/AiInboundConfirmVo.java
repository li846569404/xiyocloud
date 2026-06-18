package org.dromara.xiye.domain.vo;

import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.math.BigDecimal;

/**
 * AI 入库确认响应对象。
 *
 * @author Xiyo
 */
@Data
public class AiInboundConfirmVo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 入库单ID。
     */
    private Long inboundId;

    /**
     * 入库单号。
     */
    private String inboundNo;

    /**
     * 入库总件数。
     */
    private Integer totalQty;

    /**
     * 入库成本总额。
     */
    private BigDecimal totalCostAmount;

    /**
     * 新建 SPU 数量。
     */
    private Integer createdSpuCount;

    /**
     * 新建 SKU 数量。
     */
    private Integer createdSkuCount;

    /**
     * 库存变更 SKU 数量。
     */
    private Integer stockChangedCount;

}
