package org.dromara.xiye.domain.vo;

import lombok.Data;

import java.io.Serial;
import java.io.Serializable;

/**
 * 商户端库存预警视图对象。
 *
 * @author Xiyo
 */
@Data
public class MerchantStockWarningVo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    private Long spuId;

    private Long skuId;

    private String warningType;

    private String goodsName;

    private String styleNo;

    private String skuCode;

    private String barcode;

    private String colorName;

    private String sizeName;

    private Integer currentQty;

    private Integer warnStock;

    private String suggestion;

}
