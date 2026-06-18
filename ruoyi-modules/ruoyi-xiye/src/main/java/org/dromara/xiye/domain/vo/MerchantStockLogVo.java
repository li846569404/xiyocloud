package org.dromara.xiye.domain.vo;

import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 商户端库存流水聚合视图对象。
 *
 * @author Xiyo
 */
@Data
public class MerchantStockLogVo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    private Long logId;

    private Long storeId;

    private String storeName;

    private Long spuId;

    private Long skuId;

    private String goodsName;

    private String styleNo;

    private String skuCode;

    private String barcode;

    private String colorName;

    private String sizeName;

    private String flowType;

    private String bizType;

    private Long bizId;

    private String bizNo;

    private Integer beforeQty;

    private Integer changeQty;

    private Integer afterQty;

    private Long operatorId;

    private LocalDateTime createTime;

    private String remark;

}
