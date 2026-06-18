package org.dromara.xiye.domain.bo;

import io.github.linpeilie.annotations.AutoMapper;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import org.dromara.common.core.validate.AddGroup;
import org.dromara.common.core.validate.EditGroup;
import org.dromara.xiye.domain.GoodsSku;

import java.io.Serial;
import java.io.Serializable;
import java.math.BigDecimal;

/**
 * 西野序商品SKU业务对象 xiyo_goods_sku
 *
 * @author Xiyo
 * @date 2026-06-16
 */
@Data
@AutoMapper(target = GoodsSku.class, reverseConvertGenerate = false)
public class GoodsSkuBo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * SKU ID
     */
    @NotNull(message = "SKU ID不能为空", groups = {EditGroup.class})
    private Long skuId;

    /**
     * 租户ID/商户ID
     */
    @NotBlank(message = "租户ID/商户ID不能为空", groups = {AddGroup.class, EditGroup.class})
    private String tenantId;

    /**
     * SPU ID
     */
    @NotNull(message = "SPU ID不能为空", groups = {AddGroup.class, EditGroup.class})
    private Long spuId;

    /**
     * SKU编码
     */
    @NotBlank(message = "SKU编码不能为空", groups = {AddGroup.class, EditGroup.class})
    private String skuCode;

    /**
     * 条码
     */
    @NotBlank(message = "条码不能为空", groups = {AddGroup.class, EditGroup.class})
    private String barcode;

    /**
     * 颜色名称
     */
    @NotBlank(message = "颜色名称不能为空", groups = {AddGroup.class, EditGroup.class})
    private String colorName;

    /**
     * 尺码名称
     */
    @NotBlank(message = "尺码名称不能为空", groups = {AddGroup.class, EditGroup.class})
    private String sizeName;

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

    /**
     * 预警库存
     */
    private Integer warnStock;

    /**
     * 状态（normal正常 disabled停用）
     */
    private String status;

    /**
     * 备注
     */
    private String remark;

}
