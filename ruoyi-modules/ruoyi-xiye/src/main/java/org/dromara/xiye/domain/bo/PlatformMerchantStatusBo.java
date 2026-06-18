package org.dromara.xiye.domain.bo;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;

/**
 * 平台商户状态修改对象。
 *
 * @author Xiyo
 */
@Data
public class PlatformMerchantStatusBo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @NotBlank(message = "商户状态不能为空")
    private String status;

}
