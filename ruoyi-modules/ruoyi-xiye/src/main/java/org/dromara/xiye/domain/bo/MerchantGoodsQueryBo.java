package org.dromara.xiye.domain.bo;

import lombok.Data;

import java.io.Serial;
import java.io.Serializable;

/**
 * 商户端商品库存查询对象。
 *
 * @author Xiyo
 */
@Data
public class MerchantGoodsQueryBo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 当前门店ID
     */
    private Long storeId;

    /**
     * 是否查询全部门店
     */
    private Boolean allStore;

    /**
     * 商品名称 / 款号 / 条码 / SKU编码
     */
    private String keyword;

    /**
     * 分类ID
     */
    private Long categoryId;

    /**
     * 库存状态 normal/low/zero/disabled
     */
    private String stockStatus;

}
