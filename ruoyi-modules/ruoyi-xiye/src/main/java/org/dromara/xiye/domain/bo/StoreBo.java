package org.dromara.xiye.domain.bo;

import io.github.linpeilie.annotations.AutoMapper;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import org.dromara.common.core.validate.AddGroup;
import org.dromara.common.core.validate.EditGroup;
import org.dromara.xiye.domain.Store;

import java.io.Serial;
import java.io.Serializable;

/**
 * 西野序门店业务对象 xiyo_store
 *
 * @author Xiyo
 * @date 2026-06-16
 */
@Data
@AutoMapper(target = Store.class, reverseConvertGenerate = false)
public class StoreBo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 门店ID
     */
    @NotNull(message = "门店ID不能为空", groups = {EditGroup.class})
    private Long storeId;

    /**
     * 租户ID/商户ID
     */
    @NotBlank(message = "租户ID/商户ID不能为空", groups = {AddGroup.class, EditGroup.class})
    private String tenantId;

    /**
     * 门店名称
     */
    @NotBlank(message = "门店名称不能为空", groups = {AddGroup.class, EditGroup.class})
    private String storeName;

    /**
     * 门店编码
     */
    private String storeCode;

    /**
     * 联系人
     */
    private String contactName;

    /**
     * 联系电话
     */
    private String contactPhone;

    /**
     * 门店地址
     */
    private String address;

    /**
     * 是否默认门店（Y是 N否）
     */
    private String isDefault;

    /**
     * 状态（normal正常 disabled停用）
     */
    private String status;

    /**
     * 备注
     */
    private String remark;

}
