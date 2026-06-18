package org.dromara.xiye.domain.vo;

import lombok.Data;

import java.io.Serial;
import java.io.Serializable;

/**
 * 西野序SKU可用库存视图对象
 *
 * @author Xiyo
 * @date 2026-06-16
 */
@Data
public class StockAvailableVo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * SKU ID
     */
    private Long skuId;

    /**
     * 当前库存
     */
    private Integer currentQty;

    /**
     * 锁定库存
     */
    private Integer lockedQty;

    /**
     * 可用库存
     */
    private Integer availableQty;

}
