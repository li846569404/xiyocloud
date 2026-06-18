package org.dromara.xiye.domain.vo;

import io.github.linpeilie.annotations.AutoMapper;
import lombok.Data;
import org.dromara.xiye.domain.AiQuotaRecord;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 西野序AI额度流水视图对象 xiyo_ai_quota_record
 *
 * @author Xiyo
 */
@Data
@AutoMapper(target = AiQuotaRecord.class)
public class AiQuotaRecordVo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    private Long recordId;
    private String tenantId;
    private String merchantName;
    private String changeType;
    private String bizType;
    private Long bizId;
    private Integer changeAmount;
    private Integer beforeAmount;
    private Integer afterAmount;
    private Long operatorId;
    private String operatorName;
    private String remark;
    private LocalDateTime createTime;

}
