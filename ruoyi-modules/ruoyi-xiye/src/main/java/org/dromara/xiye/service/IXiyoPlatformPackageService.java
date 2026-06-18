package org.dromara.xiye.service;

import org.dromara.common.core.domain.PageResult;
import org.dromara.common.mybatis.core.page.PageQuery;
import org.dromara.xiye.domain.bo.XiyoPackageBo;
import org.dromara.xiye.domain.vo.XiyoPackageVo;

import java.util.List;

/**
 * 平台套餐管理Service接口
 *
 * @author Xiyo
 */
public interface IXiyoPlatformPackageService {

    PageResult<XiyoPackageVo> queryPageList(XiyoPackageBo bo, PageQuery pageQuery);

    List<XiyoPackageVo> queryList(XiyoPackageBo bo);

    XiyoPackageVo queryById(Long packageId);

    Boolean insertByBo(XiyoPackageBo bo);

    Boolean updateByBo(Long packageId, XiyoPackageBo bo);

    Boolean updateStatus(Long packageId, String status);

    Boolean deleteById(Long packageId);

}
