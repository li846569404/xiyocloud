package org.dromara.xiye.domain.bo;

import lombok.Data;

import java.io.Serial;
import java.io.Serializable;

/**
 * 西野序库存变更命令对象
 *
 * @author Xiyo
 * @date 2026-06-16
 */
@Data
public class StockChangeCommand implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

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
     * 变动数量，入库和出库使用
     */
    private Integer changeQty;

    /**
     * 目标库存，库存调整使用
     */
    private Integer targetQty;

    /**
     * 业务类型（inbound入库 sale销售 refund退货 check盘点 manual手动）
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
     * 操作人ID
     */
    private Long operatorId;

    /**
     * 备注
     */
    private String remark;

}
