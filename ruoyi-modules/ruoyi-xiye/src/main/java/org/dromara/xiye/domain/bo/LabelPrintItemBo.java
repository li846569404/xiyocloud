package org.dromara.xiye.domain.bo;

import io.github.linpeilie.annotations.AutoMapper;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import org.dromara.common.core.validate.AddGroup;
import org.dromara.common.core.validate.EditGroup;
import org.dromara.xiye.domain.LabelPrintItem;

import java.io.Serial;
import java.io.Serializable;

/**
 * 西野序标签打印明细业务对象 xiyo_label_print_item
 *
 * @author Xiyo
 * @date 2026-06-16
 */
@Data
@AutoMapper(target = LabelPrintItem.class, reverseConvertGenerate = false)
public class LabelPrintItemBo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 标签打印明细ID
     */
    @NotNull(message = "标签打印明细ID不能为空", groups = {EditGroup.class})
    private Long itemId;

    /**
     * 租户ID/商户ID
     */
    @NotBlank(message = "租户ID/商户ID不能为空", groups = {AddGroup.class, EditGroup.class})
    private String tenantId;

    /**
     * 标签打印任务ID
     */
    @NotNull(message = "标签打印任务ID不能为空", groups = {AddGroup.class, EditGroup.class})
    private Long taskId;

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

}
