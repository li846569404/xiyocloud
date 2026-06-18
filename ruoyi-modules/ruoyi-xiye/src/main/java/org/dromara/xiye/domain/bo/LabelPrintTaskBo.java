package org.dromara.xiye.domain.bo;

import io.github.linpeilie.annotations.AutoMapper;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import org.dromara.common.core.validate.AddGroup;
import org.dromara.common.core.validate.EditGroup;
import org.dromara.xiye.domain.LabelPrintTask;

import java.io.Serial;
import java.io.Serializable;

/**
 * 西野序标签打印任务业务对象 xiyo_label_print_task
 *
 * @author Xiyo
 * @date 2026-06-16
 */
@Data
@AutoMapper(target = LabelPrintTask.class, reverseConvertGenerate = false)
public class LabelPrintTaskBo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 标签打印任务ID
     */
    @NotNull(message = "标签打印任务ID不能为空", groups = {EditGroup.class})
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
     * 打印来源
     */
    @NotBlank(message = "打印来源不能为空", groups = {AddGroup.class, EditGroup.class})
    private String sourceType;

    /**
     * 来源业务ID
     */
    private Long sourceId;

    /**
     * 标签模板ID
     */
    @NotNull(message = "标签模板ID不能为空", groups = {AddGroup.class, EditGroup.class})
    private Long templateId;

    /**
     * 打印总数
     */
    private Integer totalQty;

    /**
     * 已打印数量
     */
    private Integer printedQty;

    /**
     * 状态
     */
    private String status;

    /**
     * 失败原因
     */
    private String failReason;

    /**
     * 操作人ID
     */
    private Long operatorId;

}
