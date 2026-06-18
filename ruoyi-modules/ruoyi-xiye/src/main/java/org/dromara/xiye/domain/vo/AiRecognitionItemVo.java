package org.dromara.xiye.domain.vo;

import io.github.linpeilie.annotations.AutoMapper;
import lombok.Data;
import org.apache.fesod.sheet.annotation.ExcelIgnoreUnannotated;
import org.apache.fesod.sheet.annotation.ExcelProperty;
import org.dromara.xiye.domain.AiRecognitionItem;

import java.io.Serial;
import java.io.Serializable;
import java.math.BigDecimal;

/**
 * 西野序AI识别明细视图对象 xiyo_ai_recognition_item
 *
 * @author Xiyo
 * @date 2026-06-16
 */
@Data
@ExcelIgnoreUnannotated
@AutoMapper(target = AiRecognitionItem.class)
public class AiRecognitionItemVo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * AI识别明细ID
     */
    @ExcelProperty(value = "AI识别明细ID")
    private Long itemId;

    /**
     * 租户ID/商户ID
     */
    @ExcelProperty(value = "租户ID/商户ID")
    private String tenantId;

    /**
     * AI识别任务ID
     */
    @ExcelProperty(value = "AI识别任务ID")
    private Long taskId;

    /**
     * 来源图片ID
     */
    @ExcelProperty(value = "来源图片ID")
    private Long imageId;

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
     * 数量
     */
    @ExcelProperty(value = "数量")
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

    /**
     * 整体置信度
     */
    @ExcelProperty(value = "整体置信度")
    private BigDecimal confidence;

    /**
     * 字段置信度JSON字符串
     */
    @ExcelProperty(value = "字段置信度JSON字符串")
    private String confidenceJson;

    /**
     * 是否人工修改
     */
    @ExcelProperty(value = "是否人工修改")
    private String manualEdited;

    /**
     * 确认状态
     */
    @ExcelProperty(value = "确认状态")
    private String confirmStatus;

    /**
     * 备注
     */
    @ExcelProperty(value = "备注")
    private String remark;

}
