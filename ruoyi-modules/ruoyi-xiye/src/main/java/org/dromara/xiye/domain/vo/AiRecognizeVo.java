package org.dromara.xiye.domain.vo;

import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/**
 * AI OCR 识别响应对象。
 *
 * @author Xiyo
 */
@Data
public class AiRecognizeVo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * AI识别任务ID。
     */
    private Long taskId;

    /**
     * AI识别任务编号。
     */
    private String taskNo;

    /**
     * 识别任务所属门店ID。
     */
    private Long storeId;

    /**
     * 任务状态。
     */
    private String status;

    /**
     * 识别明细数量。
     */
    private Integer itemCount;

    /**
     * 平均置信度。
     */
    private BigDecimal avgConfidence;

    /**
     * 消耗AI额度。
     */
    private Integer quotaCost;

    /**
     * 识别明细。
     */
    private List<AiRecognitionItemVo> items = new ArrayList<>();

    /**
     * 识别提醒。
     */
    private List<String> warnings = new ArrayList<>();

    /**
     * 提示信息。
     */
    private String message;

}
