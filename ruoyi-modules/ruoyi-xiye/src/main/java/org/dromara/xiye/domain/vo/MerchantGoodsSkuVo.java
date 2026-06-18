package org.dromara.xiye.domain.vo;

import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.math.BigDecimal;

/**
 * 商户端商品SKU库存视图对象。
 *
 * @author Xiyo
 */
@Data
public class MerchantGoodsSkuVo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    private Long skuId;

    private Long spuId;

    private String goodsName;

    private String styleNo;

    private String categoryName;

    private String skuCode;

    private String barcode;

    private String colorName;

    private String sizeName;

    private BigDecimal costPrice;

    private BigDecimal salePrice;

    private BigDecimal tagPrice;

    private Integer warnStock;

    private Integer currentQty;

    private Integer lockedQty;

    private Integer availableQty;

    private String status;

}
