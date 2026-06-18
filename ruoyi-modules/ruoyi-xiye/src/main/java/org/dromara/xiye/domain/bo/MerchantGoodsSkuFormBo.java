package org.dromara.xiye.domain.bo;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.math.BigDecimal;

/**
 * 商户端商品 SKU 表单对象。
 *
 * @author Xiyo
 */
@Data
public class MerchantGoodsSkuFormBo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    private Long skuId;

    private String colorName;

    private String sizeName;

    @DecimalMin(value = "0", message = "成本价不能小于0")
    private BigDecimal costPrice;

    @DecimalMin(value = "0", message = "零售价不能小于0")
    private BigDecimal salePrice;

    @DecimalMin(value = "0", message = "吊牌价不能小于0")
    private BigDecimal tagPrice;

    @Min(value = 0, message = "预警库存不能小于0")
    private Integer warnStock;

    private String status;

    private String remark;
}
