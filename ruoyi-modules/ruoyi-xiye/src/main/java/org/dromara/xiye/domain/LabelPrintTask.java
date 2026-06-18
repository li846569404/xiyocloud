package org.dromara.xiye.domain;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.dromara.common.mybatis.core.domain.BaseEntity;

import java.io.Serial;

/**
 * 西野序标签打印任务对象 xiyo_label_print_task
 *
 * @author Xiyo
 * @date 2026-06-16
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("xiyo_label_print_task")
public class LabelPrintTask extends BaseEntity {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 标签打印任务ID
     */
    @TableId(value = "task_id")
    private Long taskId;

    /**
     * 租户ID/商户ID
     */
    private String tenantId;

    /**
     * 门店ID
     */
    private Long storeId;

    /**
     * 任务编号
     */
    private String taskNo;

    /**
     * 打印来源
     */
    private String sourceType;

    /**
     * 来源业务ID
     */
    private Long sourceId;

    /**
     * 标签模板ID
     */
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

    /**
     * 删除标志（0代表存在 1代表删除）
     */
    @TableLogic
    private String delFlag;

}
