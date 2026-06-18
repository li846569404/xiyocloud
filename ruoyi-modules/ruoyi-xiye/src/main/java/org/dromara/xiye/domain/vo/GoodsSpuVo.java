package org.dromara.xiye.domain.vo;

import io.github.linpeilie.annotations.AutoMapper;
import lombok.Data;
import org.apache.fesod.sheet.annotation.ExcelIgnoreUnannotated;
import org.apache.fesod.sheet.annotation.ExcelProperty;
import org.dromara.xiye.domain.GoodsSpu;

import java.io.Serial;
import java.io.Serializable;

/**
 * 西野序商品SPU视图对象 xiyo_goods_spu
 *
 * @author Xiyo
 * @date 2026-06-16
 */
@Data
@ExcelIgnoreUnannotated
@AutoMapper(target = GoodsSpu.class)
public class GoodsSpuVo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * SPU ID
     */
    @ExcelProperty(value = "SPU ID")
    private Long spuId;

    /**
     * 租户ID/商户ID
     */
    @ExcelProperty(value = "租户ID/商户ID")
    private String tenantId;

    /**
     * 分类ID
     */
    @ExcelProperty(value = "分类ID")
    private Long categoryId;

    /**
     * 商品名称
     */
    @ExcelProperty(value = "商品名称")
    private String goodsName;

    /**
     * 款号/货号
     */
    @ExcelProperty(value = "款号/货号")
    private String styleNo;

    /**
     * 品牌
     */
    @ExcelProperty(value = "品牌")
    private String brand;

    /**
     * 季节
     */
    @ExcelProperty(value = "季节")
    private String season;

    /**
     * 年份
     */
    @ExcelProperty(value = "年份")
    private String goodsYear;

    /**
     * 主图OSS ID
     */
    @ExcelProperty(value = "主图OSS ID")
    private Long mainImage;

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
