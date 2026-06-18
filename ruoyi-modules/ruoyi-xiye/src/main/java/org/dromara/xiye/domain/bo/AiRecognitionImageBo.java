package org.dromara.xiye.domain.bo;

import io.github.linpeilie.annotations.AutoMapper;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import org.dromara.common.core.validate.AddGroup;
import org.dromara.common.core.validate.EditGroup;
import org.dromara.xiye.domain.AiRecognitionImage;

import java.io.Serial;
import java.io.Serializable;

/**
 * 西野序AI识别图片业务对象 xiyo_ai_recognition_image
 *
 * @author Xiyo
 * @date 2026-06-16
 */
@Data
@AutoMapper(target = AiRecognitionImage.class, reverseConvertGenerate = false)
public class AiRecognitionImageBo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * AI识别图片ID
     */
    @NotNull(message = "AI识别图片ID不能为空", groups = {EditGroup.class})
    private Long imageId;

    /**
     * 租户ID/商户ID
     */
    @NotBlank(message = "租户ID/商户ID不能为空", groups = {AddGroup.class, EditGroup.class})
    private String tenantId;

    /**
     * AI识别任务ID
     */
    @NotNull(message = "AI识别任务ID不能为空", groups = {AddGroup.class, EditGroup.class})
    private Long taskId;

    /**
     * 图片排序
     */
    private Integer imageSort;

    /**
     * 图片OSS ID
     */
    private Long ossId;

    /**
     * 图片URL快照
     */
    private String imageUrl;

    /**
     * 状态
     */
    private String status;

    /**
     * 失败原因
     */
    private String failReason;

    /**
     * 备注
     */
    private String remark;

}
