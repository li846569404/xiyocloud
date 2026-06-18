package org.dromara.xiye.service.impl;

import lombok.RequiredArgsConstructor;
import org.dromara.xiye.domain.TenantEntitlement;
import org.dromara.xiye.domain.vo.TenantEntitlementVo;
import org.dromara.xiye.mapper.TenantEntitlementMapper;
import org.dromara.xiye.service.ITenantEntitlementService;
import org.springframework.stereotype.Service;

/**
 * 西野序商户权益快照Service业务层处理
 *
 * @author Xiyo
 */
@RequiredArgsConstructor
@Service
public class TenantEntitlementServiceImpl implements ITenantEntitlementService {

    private final TenantEntitlementMapper tenantEntitlementMapper;

    @Override
    public TenantEntitlementVo queryByTenantId(String tenantId) {
        return tenantEntitlementMapper.selectVoOne(tenantEntitlementMapper.lambda()
            .eqIfText(TenantEntitlement::getTenantId, tenantId)
            .getWrapper());
    }

}
