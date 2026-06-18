package org.dromara.xiye.domain.vo;

import io.github.linpeilie.annotations.AutoMapper;
import lombok.Data;
import org.apache.fesod.sheet.annotation.ExcelIgnoreUnannotated;
import org.apache.fesod.sheet.annotation.ExcelProperty;
import org.dromara.xiye.domain.StockLog;

import java.io.Serial;
import java.io.Serializable;

/**
 * 西野序库存流水视图对象 xiyo_stock_log
 *
 * @author Xiyo
 * @date 2026-06-16
 */
@Data
@ExcelIgnoreUnannotated
@AutoMapper(target = StockLog.class)
public class StockLogVo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 库存流水ID
     */
    @ExcelProperty(value = "库存流水ID")
    private Long logId;

    /**
     * 租户ID/商户ID
     */
    @ExcelProperty(value = "租户ID/商户ID")
    private String tenantId;

    /**
     * 门店ID
     */
    @ExcelProperty(value = "门店ID")
    private Long storeId;

    /**
     * SKU ID
     */
    @ExcelProperty(value = "SKU ID")
    private Long skuId;

    /**
     * 流水类型
     */
    @ExcelProperty(value = "流水类型")
    private String flowType;

    /**
     * 业务类型
     */
    @ExcelProperty(value = "业务类型")
    private String bizType;

    /**
     * 关联业务ID
     */
    @ExcelProperty(value = "关联业务ID")
    private Long bizId;

    /**
     * 关联业务单号
     */
    @ExcelProperty(value = "关联业务单号")
    private String bizNo;

    /**
     * 变动前库存
     */
    @ExcelProperty(value = "变动前库存")
    private Integer beforeQty;

    /**
     * 变动数量
     */
    @ExcelProperty(value = "变动数量")
    private Integer changeQty;

    /**
     * 变动后库存
     */
    @ExcelProperty(value = "变动后库存")
    private Integer afterQty;

    /**
     * 操作人ID
     */
    @ExcelProperty(value = "操作人ID")
    private Long operatorId;

    /**
     * 备注
     */
    @ExcelProperty(value = "备注")
    private String remark;

}
