package org.dromara.xiye.domain.bo;

import jakarta.validation.constraints.NotEmpty;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.util.List;

/**
 * AI 入库确认请求对象。
 *
 * @author Xiyo
 */
@Data
public class AiInboundConfirmBo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 门店ID。
     */
    private Long storeId;

    /**
     * 本次确认入库的 AI 识别明细ID。
     */
    @NotEmpty(message = "请选择需要确认入库的识别明细")
    private List<Long> selectedItemIds;

    /**
     * 是否自动创建商品 SPU。
     */
    private Boolean autoCreateGoods = true;

    /**
     * 是否自动创建商品 SKU。
     */
    private Boolean autoCreateSku = true;

    /**
     * 已有 SKU 是否覆盖价格。
     */
    private Boolean overwritePrice = false;

    /**
     * 备注。
     */
    private String remark;

}
