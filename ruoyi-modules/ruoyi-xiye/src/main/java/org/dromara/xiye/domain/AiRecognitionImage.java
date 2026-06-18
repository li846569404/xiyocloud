package org.dromara.xiye.domain;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.dromara.common.mybatis.core.domain.BaseEntity;

import java.io.Serial;

/**
 * 西野序AI识别图片对象 xiyo_ai_recognition_image
 *
 * @author Xiyo
 * @date 2026-06-16
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("xiyo_ai_recognition_image")
public class AiRecognitionImage extends BaseEntity {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * AI识别图片ID
     */
    @TableId(value = "image_id")
    private Long imageId;

    /**
     * 租户ID/商户ID
     */
    private String tenantId;

    /**
     * AI识别任务ID
     */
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

    /**
     * 删除标志（0代表存在 1代表删除）
     */
    @TableLogic
    private String delFlag;

}
