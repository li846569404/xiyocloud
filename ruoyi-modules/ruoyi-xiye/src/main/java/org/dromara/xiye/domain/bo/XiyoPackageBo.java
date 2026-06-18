package org.dromara.xiye.domain.bo;

import io.github.linpeilie.annotations.AutoMapper;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import org.dromara.common.core.validate.AddGroup;
import org.dromara.common.core.validate.EditGroup;
import org.dromara.xiye.domain.XiyoPackage;

import java.io.Serial;
import java.io.Serializable;
import java.math.BigDecimal;

/**
 * 西野序SaaS套餐业务对象 xiyo_package
 *
 * @author Xiyo
 */
@Data
@AutoMapper(target = XiyoPackage.class, reverseConvertGenerate = false)
public class XiyoPackageBo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @NotNull(message = "套餐ID不能为空", groups = {EditGroup.class})
    private Long packageId;

    @NotBlank(message = "套餐编码不能为空", groups = {AddGroup.class, EditGroup.class})
    private String packageCode;

    @NotBlank(message = "套餐名称不能为空", groups = {AddGroup.class, EditGroup.class})
    private String packageName;

    private String packageDesc;

    @NotNull(message = "套餐价格不能为空", groups = {AddGroup.class, EditGroup.class})
    private BigDecimal price;

    @Min(value = 1, message = "有效天数必须大于0", groups = {AddGroup.class, EditGroup.class})
    private Integer durationDays;

    @Min(value = 0, message = "门店数量不能小于0", groups = {AddGroup.class, EditGroup.class})
    private Integer storeLimit;

    @Min(value = 0, message = "员工数量不能小于0", groups = {AddGroup.class, EditGroup.class})
    private Integer staffLimit;

    private Integer goodsLimit;

    @Min(value = 0, message = "AI额度不能小于0", groups = {AddGroup.class, EditGroup.class})
    private Integer aiQuota;

    private Integer labelPrintLimit;

    private Integer sortOrder;

    private String status;

    private String isDefaultTrial;

    private String featureConfig;

    private String remark;

}
