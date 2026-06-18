package org.dromara.xiye.domain.vo;

import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 平台AI额度视图对象
 *
 * @author Xiyo
 */
@Data
public class PlatformAiQuotaVo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    private String tenantId;
    private String merchantName;
    private String packageCode;
    private String packageName;
    private Integer aiTotalQuota;
    private Integer aiUsedQuota;
    private Integer aiRemainQuota;
    private Integer todayUsedQuota;
    private Integer monthUsedQuota;
    private String status;
    private LocalDateTime expireTime;

}
