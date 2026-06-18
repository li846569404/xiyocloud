package org.dromara.xiye.domain.vo;

import io.github.linpeilie.annotations.AutoMapper;
import lombok.Data;
import org.apache.fesod.sheet.annotation.ExcelIgnoreUnannotated;
import org.apache.fesod.sheet.annotation.ExcelProperty;
import org.dromara.xiye.domain.GoodsSku;

import java.io.Serial;
import java.io.Serializable;
import java.math.BigDecimal;

/**
 * 西野序商品SKU视图对象 xiyo_goods_sku
 *
 * @author Xiyo
 * @date 2026-06-16
 */
@Data
@ExcelIgnoreUnannotated
@AutoMapper(target = GoodsSku.class)
public class GoodsSkuVo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * SKU ID
     */
    @ExcelProperty(value = "SKU ID")
    private Long skuId;

    /**
     * 租户ID/商户ID
     */
    @ExcelProperty(value = "租户ID/商户ID")
    private String tenantId;

    /**
     * SPU ID
     */
    @ExcelProperty(value = "SPU ID")
    private Long spuId;

    /**
     * SKU编码
     */
    @ExcelProperty(value = "SKU编码")
    private String skuCode;

    /**
     * 条码
     */
    @ExcelProperty(value = "条码")
    private String barcode;

    /**
     * 颜色名称
     */
    @ExcelProperty(value = "颜色名称")
    private String colorName;

    /**
     * 尺码名称
     */
    @ExcelProperty(value = "尺码名称")
    private String sizeName;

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

    /**
     * 预警库存
     */
    @ExcelProperty(value = "预警库存")
    private Integer warnStock;

    /**
     * 状态
     */
    @ExcelProperty(value = "状态")
    private String status;

    /**
     * 备注
     */
    @ExcelProperty(value = "备注")
    private String remark;

}
