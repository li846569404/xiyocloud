package org.dromara.xiye.service.impl;

import lombok.RequiredArgsConstructor;
import org.dromara.xiye.domain.TenantProfile;
import org.dromara.xiye.domain.vo.TenantProfileVo;
import org.dromara.xiye.mapper.TenantProfileMapper;
import org.dromara.xiye.service.ITenantProfileService;
import org.springframework.stereotype.Service;

/**
 * 西野序商户档案Service业务层处理
 *
 * @author Xiyo
 */
@RequiredArgsConstructor
@Service
public class TenantProfileServiceImpl implements ITenantProfileService {

    private final TenantProfileMapper tenantProfileMapper;

    @Override
    public TenantProfileVo queryByTenantId(String tenantId) {
        return tenantProfileMapper.selectVoOne(tenantProfileMapper.lambda()
            .eqIfText(TenantProfile::getTenantId, tenantId)
            .getWrapper());
    }

}
