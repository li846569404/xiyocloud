package org.dromara.xiye.domain.bo;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;

/**
 * 商户端员工状态修改对象。
 *
 * @author Xiyo
 */
@Data
public class MerchantStaffStatusBo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 绑定状态 normal正常 disabled停用
     */
    @NotBlank(message = "状态不能为空")
    private String status;

}

