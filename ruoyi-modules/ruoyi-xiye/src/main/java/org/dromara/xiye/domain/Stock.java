package org.dromara.xiye.domain;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.Version;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.dromara.common.mybatis.core.domain.BaseEntity;

import java.io.Serial;

/**
 * 西野序库存对象 xiyo_stock
 *
 * @author Xiyo
 * @date 2026-06-16
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("xiyo_stock")
public class Stock extends BaseEntity {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 库存ID
     */
    @TableId(value = "stock_id")
    private Long stockId;

    /**
     * 租户ID/商户ID
     */
    private String tenantId;

    /**
     * 门店ID
     */
    private Long storeId;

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
     * 乐观锁版本
     */
    @Version
    private Integer version;

    /**
     * 删除标志（0代表存在 1代表删除）
     */
    @TableLogic
    private String delFlag;

}
