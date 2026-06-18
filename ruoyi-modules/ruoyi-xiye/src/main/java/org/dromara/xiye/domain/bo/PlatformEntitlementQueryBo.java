package org.dromara.xiye.domain.bo;

import lombok.Data;

import java.io.Serial;
import java.io.Serializable;

/**
 * 平台商户权益查询对象
 *
 * @author Xiyo
 */
@Data
public class PlatformEntitlementQueryBo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    private String merchantName;
    private String packageCode;
    private String status;
    private String expireStatus;

}
