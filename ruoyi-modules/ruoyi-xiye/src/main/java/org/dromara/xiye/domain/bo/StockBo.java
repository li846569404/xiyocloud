package org.dromara.xiye.domain.bo;

import io.github.linpeilie.annotations.AutoMapper;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import org.dromara.common.core.validate.AddGroup;
import org.dromara.common.core.validate.EditGroup;
import org.dromara.xiye.domain.Stock;

import java.io.Serial;
import java.io.Serializable;

/**
 * 西野序库存业务对象 xiyo_stock
 *
 * @author Xiyo
 * @date 2026-06-16
 */
@Data
@AutoMapper(target = Stock.class, reverseConvertGenerate = false)
public class StockBo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 库存ID
     */
    @NotNull(message = "库存ID不能为空", groups = {EditGroup.class})
    private Long stockId;

    /**
     * 租户ID/商户ID
     */
    @NotBlank(message = "租户ID/商户ID不能为空", groups = {AddGroup.class, EditGroup.class})
    private String tenantId;

    /**
     * 门店ID
     */
    @NotNull(message = "门店ID不能为空", groups = {AddGroup.class, EditGroup.class})
    private Long storeId;

    /**
     * SKU ID
     */
    @NotNull(message = "SKU ID不能为空", groups = {AddGroup.class, EditGroup.class})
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
     * 乐观锁版本
     */
    private Integer version;

}
