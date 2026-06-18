package org.dromara.xiye.service;

import org.dromara.xiye.domain.vo.TenantProfileVo;

/**
 * 西野序商户档案Service接口
 *
 * @author Xiyo
 */
public interface ITenantProfileService {

    /**
     * 根据租户ID查询商户档案。
     *
     * @param tenantId 租户ID/商户ID
     * @return 商户档案
     */
    TenantProfileVo queryByTenantId(String tenantId);

}
