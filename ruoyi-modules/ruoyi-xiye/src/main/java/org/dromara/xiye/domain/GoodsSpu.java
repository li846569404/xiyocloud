package org.dromara.xiye.domain;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.dromara.common.mybatis.core.domain.BaseEntity;

import java.io.Serial;

/**
 * 西野序商品SPU对象 xiyo_goods_spu
 *
 * @author Xiyo
 * @date 2026-06-16
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("xiyo_goods_spu")
public class GoodsSpu extends BaseEntity {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * SPU ID
     */
    @TableId(value = "spu_id")
    private Long spuId;

    /**
     * 租户ID/商户ID
     */
    private String tenantId;

    /**
     * 分类ID
     */
    private Long categoryId;

    /**
     * 商品名称
     */
    private String goodsName;

    /**
     * 款号/货号
     */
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

    /**
     * 删除标志（0代表存在 1代表删除）
     */
    @TableLogic
    private String delFlag;

}
