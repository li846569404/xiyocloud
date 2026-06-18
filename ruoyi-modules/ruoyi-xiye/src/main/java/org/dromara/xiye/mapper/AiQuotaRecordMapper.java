package org.dromara.xiye.mapper;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.apache.ibatis.annotations.Param;
import org.dromara.common.mybatis.core.mapper.BaseMapperPlus;
import org.dromara.xiye.domain.AiQuotaRecord;
import org.dromara.xiye.domain.bo.PlatformAiQuotaRecordQueryBo;
import org.dromara.xiye.domain.vo.AiQuotaRecordVo;

/**
 * 西野序AI额度流水Mapper接口
 *
 * @author Xiyo
 */
public interface AiQuotaRecordMapper extends BaseMapperPlus<AiQuotaRecord, AiQuotaRecordVo> {

    Page<AiQuotaRecordVo> selectPlatformRecordPage(@Param("page") Page<AiQuotaRecordVo> page,
                                                   @Param("bo") PlatformAiQuotaRecordQueryBo bo);

}
