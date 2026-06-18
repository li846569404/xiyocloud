package org.dromara.xiye.domain.bo;

import io.github.linpeilie.annotations.AutoMapper;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import org.dromara.common.core.validate.AddGroup;
import org.dromara.common.core.validate.EditGroup;
import org.dromara.xiye.domain.StockLog;

import java.io.Serial;
import java.io.Serializable;

/**
 * 西野序库存流水业务对象 xiyo_stock_log
 *
 * @author Xiyo
 * @date 2026-06-16
 */
@Data
@AutoMapper(target = StockLog.class, reverseConvertGenerate = false)
public class StockLogBo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 库存流水ID
     */
    @NotNull(message = "库存流水ID不能为空", groups = {EditGroup.class})
    private Long logId;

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
     * 流水类型
     */
    @NotBlank(message = "流水类型不能为空", groups = {AddGroup.class, EditGroup.class})
    private String flowType;

    /**
     * 业务类型
     */
    @NotBlank(message = "业务类型不能为空", groups = {AddGroup.class, EditGroup.class})
    private String bizType;

    /**
     * 关联业务ID
     */
    private Long bizId;

    /**
     * 关联业务单号
     */
    private String bizNo;

    /**
     * 变动前库存
     */
    private Integer beforeQty;

    /**
     * 变动数量
     */
    private Integer changeQty;

    /**
     * 变动后库存
     */
    private Integer afterQty;

    /**
     * 操作人ID
     */
    private Long operatorId;

    /**
     * 备注
     */
    private String remark;

}
