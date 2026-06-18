package org.dromara.xiye.domain.bo;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.util.List;

/**
 * AI 识别明细批量人工编辑对象。
 *
 * @author Xiyo
 */
@Data
public class AiRecognitionItemBatchUpdateBo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * AI识别任务ID。
     */
    @NotNull(message = "识别任务ID不能为空")
    private Long taskId;

    /**
     * 待保存明细。
     */
    @Valid
    @NotEmpty(message = "识别明细不能为空")
    private List<AiRecognitionItemUpdateBo> items;

}
