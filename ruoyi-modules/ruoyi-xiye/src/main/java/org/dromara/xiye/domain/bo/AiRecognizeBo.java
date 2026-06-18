package org.dromara.xiye.domain.bo;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.util.List;

/**
 * AI OCR 识别请求对象。
 *
 * @author Xiyo
 */
@Data
public class AiRecognizeBo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 门店ID。
     */
    @NotNull(message = "门店ID不能为空")
    private Long storeId;

    /**
     * 来源类型：purchase_order、chat、excel、tag、image 等。
     */
    private String sourceType;

    /**
     * 图片 OSS ID 列表。
     */
    private List<Long> imageOssIds;

    /**
     * 图片 URL 列表。
     */
    private List<String> imageUrls;

    /**
     * 备注。
     */
    private String remark;

}
