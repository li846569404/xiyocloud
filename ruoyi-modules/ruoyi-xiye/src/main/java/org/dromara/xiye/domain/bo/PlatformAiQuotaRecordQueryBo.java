package org.dromara.xiye.domain.bo;

import lombok.Data;

import java.io.Serial;
import java.io.Serializable;

/**
 * 平台AI额度流水查询对象
 *
 * @author Xiyo
 */
@Data
public class PlatformAiQuotaRecordQueryBo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    private String tenantId;
    private String merchantName;
    private String changeType;

}
