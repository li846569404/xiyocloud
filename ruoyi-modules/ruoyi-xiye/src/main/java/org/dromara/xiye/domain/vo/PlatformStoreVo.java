package org.dromara.xiye.domain.vo;

import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 平台门店视图对象
 *
 * @author Xiyo
 */
@Data
public class PlatformStoreVo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    private Long storeId;
    private String tenantId;
    private String merchantName;
    private String storeName;
    private String storeCode;
    private String contactName;
    private String contactPhone;
    private String address;
    private String isDefault;
    private String status;
    private LocalDateTime createTime;
    private String remark;

}
