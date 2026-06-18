package org.dromara.xiye.domain.bo;

import io.github.linpeilie.annotations.AutoMapper;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import org.dromara.common.core.validate.AddGroup;
import org.dromara.common.core.validate.EditGroup;
import org.dromara.xiye.domain.InboundOrderItem;

import java.io.Serial;
import java.io.Serializable;
import java.math.BigDecimal;

/**
 * 西野序入库单明细业务对象 xiyo_inbound_order_item
 *
 * @author Xiyo
 * @date 2026-06-16
 */
@Data
@AutoMapper(target = InboundOrderItem.class, reverseConvertGenerate = false)
public class InboundOrderItemBo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 入库明细ID
     */
    @NotNull(message = "入库明细ID不能为空", groups = {EditGroup.class})
    private Long itemId;

    /**
     * 租户ID/商户ID
     */
    @NotBlank(message = "租户ID/商户ID不能为空", groups = {AddGroup.class, EditGroup.class})
    private String tenantId;

    /**
     * 入库单ID
     */
    @NotNull(message = "入库单ID不能为空", groups = {AddGroup.class, EditGroup.class})
    private Long inboundId;

    /**
     * SPU ID
     */
    private Long spuId;

    /**
     * SKU ID
     */
    @NotNull(message = "SKU ID不能为空", groups = {AddGroup.class, EditGroup.class})
    private Long skuId;

    /**
     * 条码快照
     */
    private String barcode;

    /**
     * 商品名称快照
     */
    private String goodsName;

    /**
     * 颜色名称快照
     */
    private String colorName;

    /**
     * 尺码名称快照
     */
    private String sizeName;

    /**
     * 入库数量
     */
    private Integer qty;

    /**
     * 成本价
     */
    private BigDecimal costPrice;

    /**
     * 零售价
     */
    private BigDecimal salePrice;

    /**
     * 吊牌价
     */
    private BigDecimal tagPrice;

}
