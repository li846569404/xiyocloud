package org.dromara.xiye.domain.vo;

import io.github.linpeilie.annotations.AutoMapper;
import lombok.Data;
import org.apache.fesod.sheet.annotation.ExcelIgnoreUnannotated;
import org.apache.fesod.sheet.annotation.ExcelProperty;
import org.dromara.xiye.domain.Stock;

import java.io.Serial;
import java.io.Serializable;

/**
 * 西野序库存视图对象 xiyo_stock
 *
 * @author Xiyo
 * @date 2026-06-16
 */
@Data
@ExcelIgnoreUnannotated
@AutoMapper(target = Stock.class)
public class StockVo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 库存ID
     */
    @ExcelProperty(value = "库存ID")
    private Long stockId;

    /**
     * 租户ID/商户ID
     */
    @ExcelProperty(value = "租户ID/商户ID")
    private String tenantId;

    /**
     * 门店ID
     */
    @ExcelProperty(value = "门店ID")
    private Long storeId;

    /**
     * SKU ID
     */
    @ExcelProperty(value = "SKU ID")
    private Long skuId;

    /**
     * 当前库存
     */
    @ExcelProperty(value = "当前库存")
    private Integer currentQty;

    /**
     * 锁定库存
     */
    @ExcelProperty(value = "锁定库存")
    private Integer lockedQty;

    /**
     * 乐观锁版本
     */
    @ExcelProperty(value = "乐观锁版本")
    private Integer version;

}
