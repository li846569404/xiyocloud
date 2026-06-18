package org.dromara.xiye.domain.bo;

import io.github.linpeilie.annotations.AutoMapper;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import org.dromara.common.core.validate.AddGroup;
import org.dromara.common.core.validate.EditGroup;
import org.dromara.xiye.domain.LabelTemplate;

import java.io.Serial;
import java.io.Serializable;
import java.math.BigDecimal;

/**
 * 西野序标签模板业务对象 xiyo_label_template
 *
 * @author Xiyo
 * @date 2026-06-16
 */
@Data
@AutoMapper(target = LabelTemplate.class, reverseConvertGenerate = false)
public class LabelTemplateBo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 标签模板ID
     */
    @NotNull(message = "标签模板ID不能为空", groups = {EditGroup.class})
    private Long templateId;

    /**
     * 租户ID/商户ID
     */
    @NotBlank(message = "租户ID/商户ID不能为空", groups = {AddGroup.class, EditGroup.class})
    private String tenantId;

    /**
     * 模板名称
     */
    @NotBlank(message = "模板名称不能为空", groups = {AddGroup.class, EditGroup.class})
    private String templateName;

    /**
     * 标签宽度mm
     */
    @NotNull(message = "标签宽度mm不能为空", groups = {AddGroup.class, EditGroup.class})
    private BigDecimal widthMm;

    /**
     * 标签高度mm
     */
    @NotNull(message = "标签高度mm不能为空", groups = {AddGroup.class, EditGroup.class})
    private BigDecimal heightMm;

    /**
     * 模板配置JSON字符串
     */
    private String templateConfig;

    /**
     * 是否默认模板（Y是 N否）
     */
    private String isDefault;

    /**
     * 状态（normal正常 disabled停用）
     */
    private String status;

    /**
     * 备注
     */
    private String remark;

}
