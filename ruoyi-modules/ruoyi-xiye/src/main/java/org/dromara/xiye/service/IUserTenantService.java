package org.dromara.xiye.service;

import org.dromara.xiye.domain.vo.UserTenantVo;

/**
 * 西野序用户商户门店绑定Service接口
 *
 * @author Xiyo
 */
public interface IUserTenantService {

    /**
     * 根据用户ID查询当前用户商户绑定。
     *
     * @param userId 系统用户ID
     * @return 用户商户绑定
     */
    UserTenantVo queryByUserId(Long userId);

}
