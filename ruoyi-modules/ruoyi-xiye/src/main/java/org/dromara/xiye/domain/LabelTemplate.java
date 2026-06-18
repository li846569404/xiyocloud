package org.dromara.xiye.domain;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.dromara.common.mybatis.core.domain.BaseEntity;

import java.io.Serial;
import java.math.BigDecimal;

/**
 * 西野序标签模板对象 xiyo_label_template
 *
 * @author Xiyo
 * @date 2026-06-16
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("xiyo_label_template")
public class LabelTemplate extends BaseEntity {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 标签模板ID
     */
    @TableId(value = "template_id")
    private Long templateId;

    /**
     * 租户ID/商户ID
     */
    private String tenantId;

    /**
     * 模板名称
     */
    private String templateName;

    /**
     * 标签宽度mm
     */
    private BigDecimal widthMm;

    /**
     * 标签高度mm
     */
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

    /**
     * 删除标志（0代表存在 1代表删除）
     */
    @TableLogic
    private String delFlag;

}
