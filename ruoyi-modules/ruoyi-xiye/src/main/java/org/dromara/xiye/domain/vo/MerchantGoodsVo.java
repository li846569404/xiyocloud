package org.dromara.xiye.domain.vo;

import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/**
 * 商户端商品库存聚合视图对象。
 *
 * @author Xiyo
 */
@Data
public class MerchantGoodsVo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    private Long spuId;

    private String goodsName;

    private String styleNo;

    private Long categoryId;

    private String categoryName;

    private String brand;

    private String season;

    private String goodsYear;

    private Long mainImage;

    private String status;

    private String remark;

    private Integer skuCount = 0;

    private Integer totalStock = 0;

    private Integer lockedStock = 0;

    private Integer availableStock = 0;

    private Integer warningSkuCount = 0;

    private BigDecimal minSalePrice;

    private BigDecimal maxSalePrice;

    private BigDecimal minTagPrice;

    private BigDecimal maxTagPrice;

    private String stockStatus;

    private List<MerchantGoodsSkuVo> skus = new ArrayList<>();

}
