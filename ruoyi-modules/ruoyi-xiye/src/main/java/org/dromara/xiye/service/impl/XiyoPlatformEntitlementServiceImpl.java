package org.dromara.xiye.service.impl;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.RequiredArgsConstructor;
import org.dromara.common.core.domain.PageResult;
import org.dromara.common.core.exception.ServiceException;
import org.dromara.common.core.utils.StringUtils;
import org.dromara.common.mybatis.core.page.PageQuery;
import org.dromara.xiye.domain.TenantEntitlement;
import org.dromara.xiye.domain.TenantProfile;
import org.dromara.xiye.domain.bo.PlatformEntitlementEditBo;
import org.dromara.xiye.domain.bo.PlatformEntitlementQueryBo;
import org.dromara.xiye.domain.vo.PlatformEntitlementVo;
import org.dromara.xiye.mapper.TenantEntitlementMapper;
import org.dromara.xiye.mapper.TenantProfileMapper;
import org.dromara.xiye.service.IXiyoPlatformEntitlementService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Set;

/**
 * 平台商户权益Service业务层处理
 *
 * @author Xiyo
 */
@RequiredArgsConstructor
@Service
public class XiyoPlatformEntitlementServiceImpl implements IXiyoPlatformEntitlementService {

    private static final String NORMAL = "normal";
    private static final Set<String> ENTITLEMENT_STATUS = Set.of("normal", "trial", "disabled", "expired");

    private final TenantEntitlementMapper tenantEntitlementMapper;
    private final TenantProfileMapper tenantProfileMapper;

    @Override
    public PageResult<PlatformEntitlementVo> queryPageList(PlatformEntitlementQueryBo bo, PageQuery pageQuery) {
        Page<PlatformEntitlementVo> result = tenantEntitlementMapper.selectPlatformEntitlementPage(pageQuery.build(), bo);
        return PageResult.build(result.getRecords(), result.getTotal());
    }

    @Override
    public PlatformEntitlementVo queryDetail(String tenantId) {
        PlatformEntitlementVo detail = tenantEntitlementMapper.selectPlatformEntitlementDetail(tenantId);
        if (detail == null) {
            throw new ServiceException("商户权益不存在");
        }
        return detail;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean updateEntitlement(String tenantId, PlatformEntitlementEditBo bo) {
        validateStatus(bo.getStatus());
        PlatformEntitlementVo current = queryDetail(tenantId);
        Integer storeLimit = defaultInt(bo.getStoreLimit(), current.getStoreLimit());
        Integer staffLimit = defaultInt(bo.getStaffLimit(), current.getStaffLimit());
        Integer aiTotalQuota = defaultInt(bo.getAiTotalQuota(), current.getAiTotalQuota());
        if (storeLimit < defaultInt(current.getUsedStoreCount(), 0)) {
            throw new ServiceException("门店上限不能小于已用门店数");
        }
        if (staffLimit < defaultInt(current.getUsedStaffCount(), 0)) {
            throw new ServiceException("员工上限不能小于已用员工数");
        }
        if (aiTotalQuota < defaultInt(current.getAiUsedQuota(), 0)) {
            throw new ServiceException("AI总额度不能小于已用额度");
        }
        TenantEntitlement update = new TenantEntitlement();
        update.setEntitlementId(requireEntitlement(tenantId).getEntitlementId());
        update.setPackageCode(bo.getPackageCode());
        update.setPackageName(bo.getPackageName());
        update.setExpireTime(bo.getExpireTime());
        update.setStoreLimit(storeLimit);
        update.setStaffLimit(staffLimit);
        update.setGoodsLimit(defaultInt(bo.getGoodsLimit(), current.getGoodsLimit()));
        update.setAiQuotaTotal(aiTotalQuota);
        update.setLabelPrintQuota(defaultInt(bo.getLabelPrintLimit(), current.getLabelPrintLimit()));
        applyFeatureConfig(update, bo.getFeatureConfig());
        update.setStatus(StringUtils.blankToDefault(bo.getStatus(), NORMAL));
        update.setRemark(bo.getRemark());
        int rows = tenantEntitlementMapper.updateById(update);

        tenantProfileMapper.lambda()
            .set(TenantProfile::getPackageCode, bo.getPackageCode())
            .set(TenantProfile::getPackageName, bo.getPackageName())
            .set(TenantProfile::getExpireTime, bo.getExpireTime())
            .set(TenantProfile::getStatus, StringUtils.blankToDefault(bo.getStatus(), NORMAL))
            .eq(TenantProfile::getTenantId, tenantId)
            .update();
        return rows > 0;
    }

    private TenantEntitlement requireEntitlement(String tenantId) {
        TenantEntitlement entitlement = tenantEntitlementMapper.lambda()
            .eq(TenantEntitlement::getTenantId, tenantId)
            .one();
        if (entitlement == null) {
            throw new ServiceException("商户权益不存在");
        }
        return entitlement;
    }

    private void applyFeatureConfig(TenantEntitlement entitlement, String featureConfig) {
        if (StringUtils.isBlank(featureConfig)) {
            return;
        }
        entitlement.setAiInboundEnabled(boolFlag(featureConfig, "aiInbound"));
        entitlement.setLabelPrintEnabled(boolFlag(featureConfig, "labelPrint"));
        entitlement.setCashierEnabled(boolFlag(featureConfig, "cashier"));
        entitlement.setStockCheckEnabled(boolFlag(featureConfig, "stockCheck"));
        entitlement.setMultiStoreEnabled(boolFlag(featureConfig, "multiStore"));
        entitlement.setStaffPermissionEnabled(boolFlag(featureConfig, "staffPermission"));
        entitlement.setAdvancedReportEnabled(boolFlag(featureConfig, "advancedReport"));
        entitlement.setDataExportEnabled(boolFlag(featureConfig, "dataExport"));
        entitlement.setPrintHelperEnabled(boolFlag(featureConfig, "printHelper"));
    }

    private String boolFlag(String json, String key) {
        return json.contains("\"" + key + "\":true") || json.contains("\"" + key + "\": true") ? "Y" : "N";
    }

    private Integer defaultInt(Integer value, Integer defaultValue) {
        return value == null ? defaultValue : value;
    }

    private void validateStatus(String status) {
        if (StringUtils.isNotBlank(status) && !ENTITLEMENT_STATUS.contains(status)) {
            throw new ServiceException("权益状态不正确");
        }
    }
}
