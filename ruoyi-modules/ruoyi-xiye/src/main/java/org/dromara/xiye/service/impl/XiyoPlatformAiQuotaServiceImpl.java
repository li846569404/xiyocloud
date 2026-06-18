package org.dromara.xiye.service.impl;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.RequiredArgsConstructor;
import org.dromara.common.core.domain.PageResult;
import org.dromara.common.core.exception.ServiceException;
import org.dromara.common.core.utils.StringUtils;
import org.dromara.common.mybatis.core.page.PageQuery;
import org.dromara.common.satoken.utils.LoginHelper;
import org.dromara.xiye.domain.AiQuotaRecord;
import org.dromara.xiye.domain.TenantEntitlement;
import org.dromara.xiye.domain.bo.PlatformAiQuotaAdjustBo;
import org.dromara.xiye.domain.bo.PlatformAiQuotaQueryBo;
import org.dromara.xiye.domain.bo.PlatformAiQuotaRecordQueryBo;
import org.dromara.xiye.domain.vo.AiQuotaRecordVo;
import org.dromara.xiye.domain.vo.PlatformAiQuotaVo;
import org.dromara.xiye.mapper.AiQuotaRecordMapper;
import org.dromara.xiye.mapper.TenantEntitlementMapper;
import org.dromara.xiye.service.IXiyoPlatformAiQuotaService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 平台AI额度Service业务层处理
 *
 * @author Xiyo
 */
@RequiredArgsConstructor
@Service
public class XiyoPlatformAiQuotaServiceImpl implements IXiyoPlatformAiQuotaService {

    private final TenantEntitlementMapper tenantEntitlementMapper;
    private final AiQuotaRecordMapper aiQuotaRecordMapper;

    @Override
    public PageResult<PlatformAiQuotaVo> queryPageList(PlatformAiQuotaQueryBo bo, PageQuery pageQuery) {
        Page<PlatformAiQuotaVo> result = tenantEntitlementMapper.selectPlatformAiQuotaPage(pageQuery.build(), bo);
        return PageResult.build(result.getRecords(), result.getTotal());
    }

    @Override
    public PlatformAiQuotaVo queryDetail(String tenantId) {
        PlatformAiQuotaVo detail = tenantEntitlementMapper.selectPlatformAiQuotaDetail(tenantId);
        if (detail == null) {
            throw new ServiceException("商户AI额度账户不存在");
        }
        return detail;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean grant(String tenantId, PlatformAiQuotaAdjustBo bo) {
        return adjustTotalQuota(tenantId, bo.getAmount(), "grant", bo.getRemark());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean deduct(String tenantId, PlatformAiQuotaAdjustBo bo) {
        return adjustTotalQuota(tenantId, -bo.getAmount(), "deduct", bo.getRemark());
    }

    @Override
    public PageResult<AiQuotaRecordVo> queryRecordPageList(PlatformAiQuotaRecordQueryBo bo, PageQuery pageQuery) {
        Page<AiQuotaRecordVo> result = aiQuotaRecordMapper.selectPlatformRecordPage(pageQuery.build(), bo);
        return PageResult.build(result.getRecords(), result.getTotal());
    }

    private Boolean adjustTotalQuota(String tenantId, Integer changeAmount, String changeType, String remark) {
        TenantEntitlement entitlement = tenantEntitlementMapper.lambda()
            .eq(TenantEntitlement::getTenantId, tenantId)
            .one();
        if (entitlement == null) {
            throw new ServiceException("商户AI额度账户不存在");
        }
        int before = defaultInt(entitlement.getAiQuotaTotal(), 0);
        int used = defaultInt(entitlement.getAiQuotaUsed(), 0);
        int after = before + changeAmount;
        if (after < used) {
            throw new ServiceException("扣减后剩余额度不能小于0");
        }
        boolean updated = tenantEntitlementMapper.lambda()
            .set(TenantEntitlement::getAiQuotaTotal, after)
            .eq(TenantEntitlement::getTenantId, tenantId)
            .update();
        if (updated) {
            AiQuotaRecord record = new AiQuotaRecord();
            record.setTenantId(tenantId);
            record.setChangeType(changeType);
            record.setBizType("platform_adjust");
            record.setChangeAmount(changeAmount);
            record.setBeforeAmount(before);
            record.setAfterAmount(after);
            record.setOperatorId(LoginHelper.getUserId());
            record.setOperatorName(LoginHelper.getUsername());
            record.setRemark(StringUtils.blankToDefault(remark, "平台AI额度调整"));
            aiQuotaRecordMapper.insert(record);
        }
        return updated;
    }

    private Integer defaultInt(Integer value, Integer defaultValue) {
        return value == null ? defaultValue : value;
    }
}
