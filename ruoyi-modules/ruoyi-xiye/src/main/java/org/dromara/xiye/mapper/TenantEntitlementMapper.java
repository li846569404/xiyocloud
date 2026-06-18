package org.dromara.xiye.mapper;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.apache.ibatis.annotations.Param;
import org.dromara.common.mybatis.core.mapper.BaseMapperPlus;
import org.dromara.xiye.domain.TenantEntitlement;
import org.dromara.xiye.domain.bo.PlatformAiQuotaQueryBo;
import org.dromara.xiye.domain.bo.PlatformEntitlementQueryBo;
import org.dromara.xiye.domain.vo.PlatformAiQuotaVo;
import org.dromara.xiye.domain.vo.PlatformEntitlementVo;
import org.dromara.xiye.domain.vo.TenantEntitlementVo;

/**
 * 西野序商户权益快照Mapper接口
 *
 * @author Xiyo
 */
public interface TenantEntitlementMapper extends BaseMapperPlus<TenantEntitlement, TenantEntitlementVo> {

    Page<PlatformEntitlementVo> selectPlatformEntitlementPage(@Param("page") Page<PlatformEntitlementVo> page,
                                                              @Param("bo") PlatformEntitlementQueryBo bo);

    PlatformEntitlementVo selectPlatformEntitlementDetail(@Param("tenantId") String tenantId);

    Page<PlatformAiQuotaVo> selectPlatformAiQuotaPage(@Param("page") Page<PlatformAiQuotaVo> page,
                                                      @Param("bo") PlatformAiQuotaQueryBo bo);

    PlatformAiQuotaVo selectPlatformAiQuotaDetail(@Param("tenantId") String tenantId);
}
