package org.dromara.xiye.domain.vo;

import io.github.linpeilie.annotations.AutoMapper;
import lombok.Data;
import org.apache.fesod.sheet.annotation.ExcelIgnoreUnannotated;
import org.apache.fesod.sheet.annotation.ExcelProperty;
import org.dromara.xiye.domain.LabelPrintItem;

import java.io.Serial;
import java.io.Serializable;

/**
 * 西野序标签打印明细视图对象 xiyo_label_print_item
 *
 * @author Xiyo
 * @date 2026-06-16
 */
@Data
@ExcelIgnoreUnannotated
@AutoMapper(target = LabelPrintItem.class)
public class LabelPrintItemVo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 标签打印明细ID
     */
    @ExcelProperty(value = "标签打印明细ID")
    private Long itemId;

    /**
     * 租户ID/商户ID
     */
    @ExcelProperty(value = "租户ID/商户ID")
    private String tenantId;

    /**
     * 标签打印任务ID
     */
    @ExcelProperty(value = "标签打印任务ID")
    private Long taskId;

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
     * 应打印数量
     */
    @ExcelProperty(value = "应打印数量")
    private Integer printQty;

    /**
     * 已打印数量
     */
    @ExcelProperty(value = "已打印数量")
    private Integer printedQty;

    /**
     * 标签内容JSON快照
     */
    @ExcelProperty(value = "标签内容JSON快照")
    private String labelSnapshot;

}
