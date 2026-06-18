package org.dromara.xiye.domain.vo;

import io.github.linpeilie.annotations.AutoMapper;
import lombok.Data;
import org.apache.fesod.sheet.annotation.ExcelIgnoreUnannotated;
import org.apache.fesod.sheet.annotation.ExcelProperty;
import org.dromara.common.excel.annotation.ExcelDictFormat;
import org.dromara.common.excel.convert.ExcelDictConvert;
import org.dromara.xiye.domain.LabelTemplate;

import java.io.Serial;
import java.io.Serializable;
import java.math.BigDecimal;

/**
 * 西野序标签模板视图对象 xiyo_label_template
 *
 * @author Xiyo
 * @date 2026-06-16
 */
@Data
@ExcelIgnoreUnannotated
@AutoMapper(target = LabelTemplate.class)
public class LabelTemplateVo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 标签模板ID
     */
    @ExcelProperty(value = "标签模板ID")
    private Long templateId;

    /**
     * 租户ID/商户ID
     */
    @ExcelProperty(value = "租户ID/商户ID")
    private String tenantId;

    /**
     * 模板名称
     */
    @ExcelProperty(value = "模板名称")
    private String templateName;

    /**
     * 标签宽度mm
     */
    @ExcelProperty(value = "标签宽度mm")
    private BigDecimal widthMm;

    /**
     * 标签高度mm
     */
    @ExcelProperty(value = "标签高度mm")
    private BigDecimal heightMm;

    /**
     * 模板配置JSON字符串
     */
    @ExcelProperty(value = "模板配置JSON字符串")
    private String templateConfig;

    /**
     * 是否默认模板
     */
    @ExcelProperty(value = "是否默认模板", converter = ExcelDictConvert.class)
    @ExcelDictFormat(dictType = "sys_yes_no")
    private String isDefault;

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
