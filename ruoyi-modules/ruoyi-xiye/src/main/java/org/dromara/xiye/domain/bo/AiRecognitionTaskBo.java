package org.dromara.xiye.domain.bo;

import io.github.linpeilie.annotations.AutoMapper;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import org.dromara.common.core.validate.AddGroup;
import org.dromara.common.core.validate.EditGroup;
import org.dromara.xiye.domain.AiRecognitionTask;

import java.io.Serial;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 西野序AI识别任务业务对象 xiyo_ai_recognition_task
 *
 * @author Xiyo
 * @date 2026-06-16
 */
@Data
@AutoMapper(target = AiRecognitionTask.class, reverseConvertGenerate = false)
public class AiRecognitionTaskBo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * AI识别任务ID
     */
    @NotNull(message = "AI识别任务ID不能为空", groups = {EditGroup.class})
    private Long taskId;

    /**
     * 租户ID/商户ID
     */
    @NotBlank(message = "租户ID/商户ID不能为空", groups = {AddGroup.class, EditGroup.class})
    private String tenantId;

    /**
     * 门店ID
     */
    @NotNull(message = "门店ID不能为空", groups = {AddGroup.class, EditGroup.class})
    private Long storeId;

    /**
     * 任务编号
     */
    @NotBlank(message = "任务编号不能为空", groups = {AddGroup.class, EditGroup.class})
    private String taskNo;

    /**
     * 来源类型
     */
    private String sourceType;

    /**
     * 图片数量
     */
    private Integer imageCount;

    /**
     * 状态
     */
    private String status;

    /**
     * 平均置信度
     */
    private BigDecimal avgConfidence;

    /**
     * 消耗AI额度
     */
    private Integer quotaCost;

    /**
     * 操作人ID
     */
    private Long operatorId;

    /**
     * 确认时间
     */
    private LocalDateTime confirmTime;

    /**
     * 备注
     */
    private String remark;

}
