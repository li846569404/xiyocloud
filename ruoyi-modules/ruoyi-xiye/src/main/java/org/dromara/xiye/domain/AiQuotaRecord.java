package org.dromara.xiye.domain;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.dromara.common.mybatis.core.domain.BaseEntity;

import java.io.Serial;

/**
 * 西野序AI额度流水对象 xiyo_ai_quota_record
 *
 * @author Xiyo
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("xiyo_ai_quota_record")
public class AiQuotaRecord extends BaseEntity {

    @Serial
    private static final long serialVersionUID = 1L;

    @TableId(value = "record_id")
    private Long recordId;

    private String tenantId;

    private String changeType;

    private String bizType;

    private Long bizId;

    private Integer changeAmount;

    private Integer beforeAmount;

    private Integer afterAmount;

    private Long operatorId;

    private String operatorName;

    private String remark;

    @TableLogic
    private String delFlag;

}
