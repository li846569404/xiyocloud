package org.dromara.xiye.service;

import org.dromara.common.core.domain.PageResult;
import org.dromara.common.mybatis.core.page.PageQuery;
import org.dromara.xiye.domain.bo.PlatformStoreEditBo;
import org.dromara.xiye.domain.bo.PlatformStoreQueryBo;
import org.dromara.xiye.domain.vo.PlatformStoreVo;

/**
 * 平台门店管理Service接口
 *
 * @author Xiyo
 */
public interface IXiyoPlatformStoreService {

    PageResult<PlatformStoreVo> queryPageList(PlatformStoreQueryBo bo, PageQuery pageQuery);

    PlatformStoreVo queryDetail(Long storeId);

    Boolean updateStore(Long storeId, PlatformStoreEditBo bo);

    Boolean updateStatus(Long storeId, String status);

}
