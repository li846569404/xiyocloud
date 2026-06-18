package org.dromara.xiye.domain.bo;

import lombok.Data;

import java.io.Serial;
import java.io.Serializable;

/**
 * 平台AI额度查询对象
 *
 * @author Xiyo
 */
@Data
public class PlatformAiQuotaQueryBo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    private String merchantName;
    private String packageCode;
    private String quotaLevel;
    private String status;

}
