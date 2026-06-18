package org.dromara.xiye.domain.vo;

import io.github.linpeilie.annotations.AutoMapper;
import lombok.Data;
import org.apache.fesod.sheet.annotation.ExcelIgnoreUnannotated;
import org.apache.fesod.sheet.annotation.ExcelProperty;
import org.dromara.xiye.domain.InboundOrderItem;

import java.io.Serial;
import java.io.Serializable;
import java.math.BigDecimal;

/**
 * 西野序入库单明细视图对象 xiyo_inbound_order_item
 *
 * @author Xiyo
 * @date 2026-06-16
 */
@Data
@ExcelIgnoreUnannotated
@AutoMapper(target = InboundOrderItem.class)
public class InboundOrderItemVo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 入库明细ID
     */
    @ExcelProperty(value = "入库明细ID")
    private Long itemId;

    /**
     * 租户ID/商户ID
     */
    @ExcelProperty(value = "租户ID/商户ID")
    private String tenantId;

    /**
     * 入库单ID
     */
    @ExcelProperty(value = "入库单ID")
    private Long inboundId;

    /**
     * SPU ID
     */
    @ExcelProperty(value = "SPU ID")
    private Long spuId;

    /**
     * SKU ID
     */
    @ExcelProperty(value = "SKU ID")
    private Long skuId;

    /**
     * 条码快照
     */
    @ExcelProperty(value = "条码快照")
    private String barcode;

    /**
     * 商品名称快照
     */
    @ExcelProperty(value = "商品名称快照")
    private String goodsName;

    /**
     * 颜色名称快照
     */
    @ExcelProperty(value = "颜色名称快照")
    private String colorName;

    /**
     * 尺码名称快照
     */
    @ExcelProperty(value = "尺码名称快照")
    private String sizeName;

    /**
     * 入库数量
     */
    @ExcelProperty(value = "入库数量")
    private Integer qty;

    /**
     * 成本价
     */
    @ExcelProperty(value = "成本价")
    private BigDecimal costPrice;

    /**
     * 零售价
     */
    @ExcelProperty(value = "零售价")
    private BigDecimal salePrice;

    /**
     * 吊牌价
     */
    @ExcelProperty(value = "吊牌价")
    private BigDecimal tagPrice;

}
