package org.dromara.xiye.domain.vo;

import io.github.linpeilie.annotations.AutoMapper;
import lombok.Data;
import org.apache.fesod.sheet.annotation.ExcelIgnoreUnannotated;
import org.apache.fesod.sheet.annotation.ExcelProperty;
import org.dromara.xiye.domain.AiRecognitionTask;

import java.io.Serial;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 西野序AI识别任务视图对象 xiyo_ai_recognition_task
 *
 * @author Xiyo
 * @date 2026-06-16
 */
@Data
@ExcelIgnoreUnannotated
@AutoMapper(target = AiRecognitionTask.class)
public class AiRecognitionTaskVo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * AI识别任务ID
     */
    @ExcelProperty(value = "AI识别任务ID")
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
     * 来源类型
     */
    @ExcelProperty(value = "来源类型")
    private String sourceType;

    /**
     * 图片数量
     */
    @ExcelProperty(value = "图片数量")
    private Integer imageCount;

    /**
     * 状态
     */
    @ExcelProperty(value = "状态")
    private String status;

    /**
     * 平均置信度
     */
    @ExcelProperty(value = "平均置信度")
    private BigDecimal avgConfidence;

    /**
     * 消耗AI额度
     */
    @ExcelProperty(value = "消耗AI额度")
    private Integer quotaCost;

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
