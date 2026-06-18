package org.dromara.xiye.domain;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.dromara.common.mybatis.core.domain.BaseEntity;

import java.io.Serial;

/**
 * 西野序标签打印明细对象 xiyo_label_print_item
 *
 * @author Xiyo
 * @date 2026-06-16
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("xiyo_label_print_item")
public class LabelPrintItem extends BaseEntity {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 标签打印明细ID
     */
    @TableId(value = "item_id")
    private Long itemId;

    /**
     * 租户ID/商户ID
     */
    private String tenantId;

    /**
     * 标签打印任务ID
     */
    private Long taskId;

    /**
     * SKU ID
     */
    private Long skuId;

    /**
     * 条码快照
     */
    private String barcode;

    /**
     * 应打印数量
     */
    private Integer printQty;

    /**
     * 已打印数量
     */
    private Integer printedQty;

    /**
     * 标签内容JSON快照
     */
    private String labelSnapshot;

    /**
     * 删除标志（0代表存在 1代表删除）
     */
    @TableLogic
    private String delFlag;

}
