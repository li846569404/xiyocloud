package org.dromara.xiye.domain.vo;

import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * AI 识别任务详情视图对象。
 *
 * @author Xiyo
 */
@Data
public class AiRecognitionTaskDetailVo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * AI识别任务ID。
     */
    private Long taskId;

    /**
     * 租户ID/商户ID。
     */
    private String tenantId;

    /**
     * 门店ID。
     */
    private Long storeId;

    /**
     * 任务编号。
     */
    private String taskNo;

    /**
     * 来源类型。
     */
    private String sourceType;

    /**
     * 图片数量。
     */
    private Integer imageCount;

    /**
     * 状态。
     */
    private String status;

    /**
     * 平均置信度。
     */
    private BigDecimal avgConfidence;

    /**
     * 消耗AI额度。
     */
    private Integer quotaCost;

    /**
     * 操作人ID。
     */
    private Long operatorId;

    /**
     * 确认时间。
     */
    private LocalDateTime confirmTime;

    /**
     * 备注或失败原因。
     */
    private String remark;

    /**
     * 识别图片列表。
     */
    private List<AiRecognitionImageVo> images = new ArrayList<>();

    /**
     * 识别明细列表。
     */
    private List<AiRecognitionItemVo> items = new ArrayList<>();

    /**
     * 识别提醒。
     */
    private List<String> warnings = new ArrayList<>();

}
