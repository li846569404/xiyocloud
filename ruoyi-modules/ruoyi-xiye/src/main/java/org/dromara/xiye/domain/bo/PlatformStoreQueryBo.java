package org.dromara.xiye.domain.bo;

import lombok.Data;

import java.io.Serial;
import java.io.Serializable;

/**
 * 平台门店查询对象
 *
 * @author Xiyo
 */
@Data
public class PlatformStoreQueryBo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    private String merchantName;
    private String storeName;
    private String contactPhone;
    private String status;

}
