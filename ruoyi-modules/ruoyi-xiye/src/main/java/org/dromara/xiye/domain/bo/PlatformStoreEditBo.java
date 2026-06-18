package org.dromara.xiye.domain.bo;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;

/**
 * 平台门店编辑对象
 *
 * @author Xiyo
 */
@Data
public class PlatformStoreEditBo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @NotBlank(message = "门店名称不能为空")
    private String storeName;
    private String contactName;
    private String contactPhone;
    private String address;
    private String status;
    private String remark;

}
