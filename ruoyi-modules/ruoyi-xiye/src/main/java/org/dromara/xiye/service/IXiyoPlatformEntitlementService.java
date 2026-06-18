package org.dromara.xiye.service;

import org.dromara.common.core.domain.PageResult;
import org.dromara.common.mybatis.core.page.PageQuery;
import org.dromara.xiye.domain.bo.PlatformEntitlementEditBo;
import org.dromara.xiye.domain.bo.PlatformEntitlementQueryBo;
import org.dromara.xiye.domain.vo.PlatformEntitlementVo;

/**
 * 平台商户权益Service接口
 *
 * @author Xiyo
 */
public interface IXiyoPlatformEntitlementService {

    PageResult<PlatformEntitlementVo> queryPageList(PlatformEntitlementQueryBo bo, PageQuery pageQuery);

    PlatformEntitlementVo queryDetail(String tenantId);

    Boolean updateEntitlement(String tenantId, PlatformEntitlementEditBo bo);

}
