package org.dromara.xiye.domain;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.dromara.common.mybatis.core.domain.BaseEntity;

import java.io.Serial;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 西野序AI识别任务对象 xiyo_ai_recognition_task
 *
 * @author Xiyo
 * @date 2026-06-16
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("xiyo_ai_recognition_task")
public class AiRecognitionTask extends BaseEntity {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * AI识别任务ID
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

    /**
     * 删除标志（0代表存在 1代表删除）
     */
    @TableLogic
    private String delFlag;

}
