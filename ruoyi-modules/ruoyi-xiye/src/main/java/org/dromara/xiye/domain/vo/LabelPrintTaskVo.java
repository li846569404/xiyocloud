package org.dromara.xiye.domain.vo;

import io.github.linpeilie.annotations.AutoMapper;
import lombok.Data;
import org.apache.fesod.sheet.annotation.ExcelIgnoreUnannotated;
import org.apache.fesod.sheet.annotation.ExcelProperty;
import org.dromara.xiye.domain.LabelPrintTask;

import java.io.Serial;
import java.io.Serializable;

/**
 * 西野序标签打印任务视图对象 xiyo_label_print_task
 *
 * @author Xiyo
 * @date 2026-06-16
 */
@Data
@ExcelIgnoreUnannotated
@AutoMapper(target = LabelPrintTask.class)
public class LabelPrintTaskVo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 标签打印任务ID
     */
    @ExcelProperty(value = "标签打印任务ID")
    private Long taskId;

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
     * 任务编号
     */
    @ExcelProperty(value = "任务编号")
    private String taskNo;

    /**
     * 打印来源
     */
    @ExcelProperty(value = "打印来源")
    private String sourceType;

    /**
     * 来源业务ID
     */
    @ExcelProperty(value = "来源业务ID")
    private Long sourceId;

    /**
     * 标签模板ID
     */
    @ExcelProperty(value = "标签模板ID")
    private Long templateId;

    /**
     * 打印总数
     */
    @ExcelProperty(value = "打印总数")
    private Integer totalQty;

    /**
     * 已打印数量
     */
    @ExcelProperty(value = "已打印数量")
    private Integer printedQty;

    /**
     * 状态
     */
    @ExcelProperty(value = "状态")
    private String status;

    /**
     * 失败原因
     */
    @ExcelProperty(value = "失败原因")
    private String failReason;

    /**
     * 操作人ID
     */
    @ExcelProperty(value = "操作人ID")
    private Long operatorId;

}
