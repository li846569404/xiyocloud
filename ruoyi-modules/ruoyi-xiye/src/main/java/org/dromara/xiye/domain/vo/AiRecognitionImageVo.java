package org.dromara.xiye.domain.vo;

import io.github.linpeilie.annotations.AutoMapper;
import lombok.Data;
import org.apache.fesod.sheet.annotation.ExcelIgnoreUnannotated;
import org.apache.fesod.sheet.annotation.ExcelProperty;
import org.dromara.xiye.domain.AiRecognitionImage;

import java.io.Serial;
import java.io.Serializable;

/**
 * 西野序AI识别图片视图对象 xiyo_ai_recognition_image
 *
 * @author Xiyo
 * @date 2026-06-16
 */
@Data
@ExcelIgnoreUnannotated
@AutoMapper(target = AiRecognitionImage.class)
public class AiRecognitionImageVo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * AI识别图片ID
     */
    @ExcelProperty(value = "AI识别图片ID")
    private Long imageId;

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
     * 图片排序
     */
    @ExcelProperty(value = "图片排序")
    private Integer imageSort;

    /**
     * 图片OSS ID
     */
    @ExcelProperty(value = "图片OSS ID")
    private Long ossId;

    /**
     * 图片URL快照
     */
    @ExcelProperty(value = "图片URL快照")
    private String imageUrl;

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
     * 备注
     */
    @ExcelProperty(value = "备注")
    private String remark;

}
