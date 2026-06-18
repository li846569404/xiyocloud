package org.dromara.xiye.domain.bo;

import io.github.linpeilie.annotations.AutoMapper;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import org.dromara.common.core.validate.AddGroup;
import org.dromara.common.core.validate.EditGroup;
import org.dromara.xiye.domain.GoodsSpu;

import java.io.Serial;
import java.io.Serializable;

/**
 * 西野序商品SPU业务对象 xiyo_goods_spu
 *
 * @author Xiyo
 * @date 2026-06-16
 */
@Data
@AutoMapper(target = GoodsSpu.class, reverseConvertGenerate = false)
public class GoodsSpuBo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * SPU ID
     */
    @NotNull(message = "SPU ID不能为空", groups = {EditGroup.class})
    private Long spuId;

    /**
     * 租户ID/商户ID
     */
    @NotBlank(message = "租户ID/商户ID不能为空", groups = {AddGroup.class, EditGroup.class})
    private String tenantId;

    /**
     * 分类ID
     */
    private Long categoryId;

    /**
     * 商品名称
     */
    @NotBlank(message = "商品名称不能为空", groups = {AddGroup.class, EditGroup.class})
    private String goodsName;

    /**
     * 款号/货号
     */
    @NotBlank(message = "款号/货号不能为空", groups = {AddGroup.class, EditGroup.class})
    private String styleNo;

    /**
     * 品牌
     */
    private String brand;

    /**
     * 季节
     */
    private String season;

    /**
     * 年份
     */
    private String goodsYear;

    /**
     * 主图OSS ID
     */
    private Long mainImage;

    /**
     * 状态（on_sale在售 disabled停用）
     */
    private String status;

    /**
     * 备注
     */
    private String remark;

}
