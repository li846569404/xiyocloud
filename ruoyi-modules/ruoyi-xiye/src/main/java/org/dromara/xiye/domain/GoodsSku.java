package org.dromara.xiye.domain;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.dromara.common.mybatis.core.domain.BaseEntity;

import java.io.Serial;
import java.math.BigDecimal;

/**
 * 西野序商品SKU对象 xiyo_goods_sku
 *
 * @author Xiyo
 * @date 2026-06-16
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("xiyo_goods_sku")
public class GoodsSku extends BaseEntity {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * SKU ID
     */
    @TableId(value = "sku_id")
    private Long skuId;

    /**
     * 租户ID/商户ID
     */
    private String tenantId;

    /**
     * SPU ID
     */
    private Long spuId;

    /**
     * SKU编码
     */
    private String skuCode;

    /**
     * 条码
     */
    private String barcode;

    /**
     * 颜色名称
     */
    private String colorName;

    /**
     * 尺码名称
     */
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

    /**
     * 删除标志（0代表存在 1代表删除）
     */
    @TableLogic
    private String delFlag;

}
