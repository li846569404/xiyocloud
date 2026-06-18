package org.dromara.xiye.service.impl;

import lombok.RequiredArgsConstructor;
import org.dromara.xiye.domain.UserTenant;
import org.dromara.xiye.domain.vo.UserTenantVo;
import org.dromara.xiye.mapper.UserTenantMapper;
import org.dromara.xiye.service.IUserTenantService;
import org.springframework.stereotype.Service;

/**
 * 西野序用户商户门店绑定Service业务层处理
 *
 * @author Xiyo
 */
@RequiredArgsConstructor
@Service
public class UserTenantServiceImpl implements IUserTenantService {

    private final UserTenantMapper userTenantMapper;

    @Override
    public UserTenantVo queryByUserId(Long userId) {
        return userTenantMapper.selectVoOne(userTenantMapper.lambda()
            .eqIfPresent(UserTenant::getUserId, userId)
            .eq(UserTenant::getStatus, "normal")
            .getWrapper());
    }

}
