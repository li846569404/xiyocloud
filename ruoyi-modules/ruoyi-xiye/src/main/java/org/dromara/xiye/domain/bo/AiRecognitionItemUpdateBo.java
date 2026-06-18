package org.dromara.xiye.domain.bo;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.math.BigDecimal;

/**
 * AI 识别明细人工编辑对象。
 *
 * @author Xiyo
 */
@Data
public class AiRecognitionItemUpdateBo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * AI识别明细ID。
     */
    @NotNull(message = "识别明细ID不能为空")
    private Long itemId;

    /**
     * 商品名称。
     */
    private String goodsName;

    /**
     * 款号/货号。
     */
    private String styleNo;

    /**
     * 颜色名称。
     */
    private String colorName;

    /**
     * 尺码名称。
     */
    private String sizeName;

    /**
     * 数量。
     */
    @NotNull(message = "数量不能为空")
    @Min(value = 1, message = "数量必须大于0")
    private Integer qty;

    /**
     * 成本价。
     */
    @DecimalMin(value = "0", message = "成本价不能小于0")
    private BigDecimal costPrice;

    /**
     * 零售价。
     */
    @DecimalMin(value = "0", message = "零售价不能小于0")
    private BigDecimal salePrice;

    /**
     * 吊牌价。
     */
    @DecimalMin(value = "0", message = "吊牌价不能小于0")
    private BigDecimal tagPrice;

    /**
     * 备注。
     */
    private String remark;

}
