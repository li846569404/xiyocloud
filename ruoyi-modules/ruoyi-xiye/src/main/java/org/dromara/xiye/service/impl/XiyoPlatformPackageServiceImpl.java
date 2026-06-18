package org.dromara.xiye.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.RequiredArgsConstructor;
import org.dromara.common.core.domain.PageResult;
import org.dromara.common.core.exception.ServiceException;
import org.dromara.common.core.utils.MapstructUtils;
import org.dromara.common.core.utils.StringUtils;
import org.dromara.common.mybatis.core.page.PageQuery;
import org.dromara.common.mybatis.core.query.QueryBuilder;
import org.dromara.xiye.domain.TenantEntitlement;
import org.dromara.xiye.domain.XiyoPackage;
import org.dromara.xiye.domain.bo.XiyoPackageBo;
import org.dromara.xiye.domain.vo.XiyoPackageVo;
import org.dromara.xiye.mapper.TenantEntitlementMapper;
import org.dromara.xiye.mapper.XiyoPackageMapper;
import org.dromara.xiye.service.IXiyoPlatformPackageService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Set;

/**
 * 平台套餐管理Service业务层处理
 *
 * @author Xiyo
 */
@RequiredArgsConstructor
@Service
public class XiyoPlatformPackageServiceImpl implements IXiyoPlatformPackageService {

    private static final String NORMAL = "normal";
    private static final Set<String> PACKAGE_STATUS = Set.of("normal", "disabled");

    private final XiyoPackageMapper xiyoPackageMapper;
    private final TenantEntitlementMapper tenantEntitlementMapper;

    @Override
    public PageResult<XiyoPackageVo> queryPageList(XiyoPackageBo bo, PageQuery pageQuery) {
        Page<XiyoPackageVo> result = xiyoPackageMapper.selectVoPage(pageQuery.build(), buildQueryWrapper(bo));
        return PageResult.build(result.getRecords(), result.getTotal());
    }

    @Override
    public List<XiyoPackageVo> queryList(XiyoPackageBo bo) {
        return xiyoPackageMapper.selectVoList(buildQueryWrapper(bo));
    }

    @Override
    public XiyoPackageVo queryById(Long packageId) {
        XiyoPackageVo vo = xiyoPackageMapper.selectVoById(packageId);
        if (vo == null) {
            throw new ServiceException("套餐不存在或已删除");
        }
        return vo;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean insertByBo(XiyoPackageBo bo) {
        validateStatus(bo.getStatus());
        validatePackageCodeUnique(null, bo.getPackageCode());
        XiyoPackage entity = MapstructUtils.convert(bo, XiyoPackage.class);
        entity.setStatus(StringUtils.blankToDefault(entity.getStatus(), NORMAL));
        boolean inserted = xiyoPackageMapper.insert(entity) > 0;
        bo.setPackageId(entity.getPackageId());
        return inserted;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean updateByBo(Long packageId, XiyoPackageBo bo) {
        validateStatus(bo.getStatus());
        requirePackage(packageId);
        validatePackageCodeUnique(packageId, bo.getPackageCode());
        XiyoPackage entity = MapstructUtils.convert(bo, XiyoPackage.class);
        entity.setPackageId(packageId);
        entity.setStatus(StringUtils.blankToDefault(entity.getStatus(), NORMAL));
        return xiyoPackageMapper.updateById(entity) > 0;
    }

    @Override
    public Boolean updateStatus(Long packageId, String status) {
        validateStatus(status);
        XiyoPackage pkg = requirePackage(packageId);
        if ("disabled".equals(status) && tenantEntitlementMapper.lambda()
            .eq(TenantEntitlement::getPackageCode, pkg.getPackageCode())
            .eq(TenantEntitlement::getStatus, NORMAL)
            .exists()) {
            throw new ServiceException("当前套餐仍有关联商户，不能停用");
        }
        return xiyoPackageMapper.lambda()
            .set(XiyoPackage::getStatus, status)
            .eq(XiyoPackage::getPackageId, packageId)
            .update();
    }

    @Override
    public Boolean deleteById(Long packageId) {
        XiyoPackage pkg = requirePackage(packageId);
        if (tenantEntitlementMapper.lambda().eq(TenantEntitlement::getPackageCode, pkg.getPackageCode()).exists()) {
            throw new ServiceException("当前套餐已被商户使用，不能删除");
        }
        return xiyoPackageMapper.deleteById(packageId) > 0;
    }

    private LambdaQueryWrapper<XiyoPackage> buildQueryWrapper(XiyoPackageBo bo) {
        return QueryBuilder.lambda(XiyoPackage.class)
            .likeIfText(XiyoPackage::getPackageName, bo.getPackageName())
            .eqIfText(XiyoPackage::getPackageCode, bo.getPackageCode())
            .eqIfText(XiyoPackage::getStatus, bo.getStatus())
            .orderByAsc(XiyoPackage::getSortOrder)
            .orderByDesc(XiyoPackage::getCreateTime)
            .build();
    }

    private XiyoPackage requirePackage(Long packageId) {
        XiyoPackage pkg = xiyoPackageMapper.selectById(packageId);
        if (pkg == null) {
            throw new ServiceException("套餐不存在或已删除");
        }
        return pkg;
    }

    private void validatePackageCodeUnique(Long packageId, String packageCode) {
        XiyoPackage exists = xiyoPackageMapper.lambda()
            .eq(XiyoPackage::getPackageCode, packageCode)
            .one();
        if (exists != null && !exists.getPackageId().equals(packageId)) {
            throw new ServiceException("套餐编码已存在");
        }
    }

    private void validateStatus(String status) {
        if (StringUtils.isNotBlank(status) && !PACKAGE_STATUS.contains(status)) {
            throw new ServiceException("套餐状态不正确");
        }
    }
}
