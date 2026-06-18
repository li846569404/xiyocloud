package org.dromara.xiye.service;

import org.dromara.common.core.domain.PageResult;
import org.dromara.common.mybatis.core.page.PageQuery;
import org.dromara.xiye.domain.bo.PlatformAiQuotaAdjustBo;
import org.dromara.xiye.domain.bo.PlatformAiQuotaQueryBo;
import org.dromara.xiye.domain.bo.PlatformAiQuotaRecordQueryBo;
import org.dromara.xiye.domain.vo.AiQuotaRecordVo;
import org.dromara.xiye.domain.vo.PlatformAiQuotaVo;

/**
 * 平台AI额度Service接口
 *
 * @author Xiyo
 */
public interface IXiyoPlatformAiQuotaService {

    PageResult<PlatformAiQuotaVo> queryPageList(PlatformAiQuotaQueryBo bo, PageQuery pageQuery);

    PlatformAiQuotaVo queryDetail(String tenantId);

    Boolean grant(String tenantId, PlatformAiQuotaAdjustBo bo);

    Boolean deduct(String tenantId, PlatformAiQuotaAdjustBo bo);

    PageResult<AiQuotaRecordVo> queryRecordPageList(PlatformAiQuotaRecordQueryBo bo, PageQuery pageQuery);

}
