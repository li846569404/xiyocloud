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
 * 西野序入库单明细对象 xiyo_inbound_order_item
 *
 * @author Xiyo
 * @date 2026-06-16
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("xiyo_inbound_order_item")
public class InboundOrderItem extends BaseEntity {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 入库明细ID
     */
    @TableId(value = "item_id")
    private Long itemId;

    /**
     * 租户ID/商户ID
     */
    private String tenantId;

    /**
     * 入库单ID
     */
    private Long inboundId;

    /**
     * SPU ID
     */
    private Long spuId;

    /**
     * SKU ID
     */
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

    /**
     * 删除标志（0代表存在 1代表删除）
     */
    @TableLogic
    private String delFlag;

}
