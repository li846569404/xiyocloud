package org.dromara.xiye.service;

import org.dromara.xiye.domain.vo.TenantEntitlementVo;

/**
 * 西野序商户权益快照Service接口
 *
 * @author Xiyo
 */
public interface ITenantEntitlementService {

    /**
     * 根据租户ID查询商户权益快照。
     *
     * @param tenantId 租户ID/商户ID
     * @return 商户权益快照
     */
    TenantEntitlementVo queryByTenantId(String tenantId);

}
