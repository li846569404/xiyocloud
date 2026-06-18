package org.dromara.xiye.service.impl;

import cn.hutool.crypto.digest.BCrypt;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.dromara.common.core.domain.PageResult;
import org.dromara.common.core.exception.ServiceException;
import org.dromara.common.core.utils.StringUtils;
import org.dromara.common.mybatis.core.page.PageQuery;
import org.dromara.common.mybatis.utils.IdGeneratorUtil;
import org.dromara.common.satoken.utils.LoginHelper;
import org.dromara.system.domain.SysRole;
import org.dromara.system.domain.bo.SysUserBo;
import org.dromara.system.mapper.SysRoleMapper;
import org.dromara.system.service.ISysUserService;
import org.dromara.xiye.domain.Store;
import org.dromara.xiye.domain.TenantEntitlement;
import org.dromara.xiye.domain.TenantProfile;
import org.dromara.xiye.domain.UserTenant;
import org.dromara.xiye.domain.XiyoPackage;
import org.dromara.xiye.domain.bo.PlatformMerchantEditBo;
import org.dromara.xiye.domain.bo.PlatformMerchantQueryBo;
import org.dromara.xiye.domain.bo.PlatformMerchantRegisterBo;
import org.dromara.xiye.domain.vo.PlatformMerchantDetailVo;
import org.dromara.xiye.domain.vo.PlatformMerchantListVo;
import org.dromara.xiye.domain.vo.PlatformMerchantRegisterVo;
import org.dromara.xiye.mapper.StoreMapper;
import org.dromara.xiye.mapper.TenantEntitlementMapper;
import org.dromara.xiye.mapper.TenantProfileMapper;
import org.dromara.xiye.mapper.UserTenantMapper;
import org.dromara.xiye.mapper.XiyoPackageMapper;
import org.dromara.xiye.service.IXiyoPlatformMerchantService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Set;

/**
 * 西野序平台商户开通Service业务层处理
 *
 * @author Xiyo
 */
@Slf4j
@RequiredArgsConstructor
@Service
public class XiyoPlatformMerchantServiceImpl implements IXiyoPlatformMerchantService {

    private static final String OWNER_ROLE_KEY = "xiyo_owner";
    private static final String YES = "Y";
    private static final String NORMAL = "normal";
    private static final String SYS_USER_NORMAL = "0";
    private static final String USER_TYPE_SYS_USER = "sys_user";
    private static final String STORE_PREFIX = "ST";
    private static final String TENANT_PREFIX = "XYO";
    private static final Set<String> MERCHANT_STATUS = Set.of("normal", "trial", "disabled", "expired");

    private final TenantProfileMapper tenantProfileMapper;
    private final UserTenantMapper userTenantMapper;
    private final TenantEntitlementMapper tenantEntitlementMapper;
    private final StoreMapper storeMapper;
    private final SysRoleMapper roleMapper;
    private final ISysUserService userService;
    private final XiyoPackageMapper xiyoPackageMapper;

    @Override
    public PageResult<PlatformMerchantListVo> queryPageList(PlatformMerchantQueryBo bo, PageQuery pageQuery) {
        Page<PlatformMerchantListVo> result = tenantProfileMapper.selectPlatformMerchantPage(pageQuery.build(), bo);
        return PageResult.build(result.getRecords(), result.getTotal());
    }

    @Override
    public PlatformMerchantDetailVo queryDetail(Long profileId) {
        PlatformMerchantDetailVo detail = tenantProfileMapper.selectPlatformMerchantDetail(profileId);
        if (detail == null) {
            throw new ServiceException("商户不存在或已删除");
        }
        return detail;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public PlatformMerchantRegisterVo register(PlatformMerchantRegisterBo bo) {
        validateRegisterBo(bo);
        SysRole ownerRole = requireOwnerRole();
        String tenantId = generateTenantId();
        Store store = createDefaultStore(tenantId, bo);
        SysUserBo ownerUser = createOwnerUser(bo, ownerRole.getRoleId());
        createTenantProfile(tenantId, bo, ownerUser.getUserId(), store.getStoreId());
        createOwnerBinding(tenantId, ownerUser.getUserId(), store.getStoreId(), bo.getRemark());
        createEntitlement(tenantId, bo);
        return buildRegisterVo(tenantId, bo, ownerUser.getUserId(), store.getStoreId());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean updateMerchant(Long profileId, PlatformMerchantEditBo bo) {
        validateStatus(bo.getStatus());
        TenantProfile profile = requireTenantProfile(profileId);
        TenantProfile update = new TenantProfile();
        update.setProfileId(profileId);
        update.setMerchantName(bo.getMerchantName());
        update.setContactName(bo.getContactName());
        update.setContactPhone(bo.getContactPhone());
        update.setPackageCode(bo.getPackageCode());
        update.setPackageName(bo.getPackageName());
        update.setExpireTime(bo.getExpireTime());
        update.setStatus(StringUtils.blankToDefault(bo.getStatus(), NORMAL));
        update.setRemark(bo.getRemark());
        int profileRows = tenantProfileMapper.updateById(update);
        upsertEntitlement(profile.getTenantId(), bo);
        return profileRows > 0;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean updateStatus(Long profileId, String status) {
        validateStatus(status);
        TenantProfile profile = requireTenantProfile(profileId);
        boolean profileUpdated = tenantProfileMapper.lambda()
            .set(TenantProfile::getStatus, status)
            .eq(TenantProfile::getProfileId, profileId)
            .update();
        tenantEntitlementMapper.lambda()
            .set(TenantEntitlement::getStatus, status)
            .eq(TenantEntitlement::getTenantId, profile.getTenantId())
            .update();
        return profileUpdated;
    }

    private void validateRegisterBo(PlatformMerchantRegisterBo bo) {
        validateStatus(bo.getStatus());
        SysUserBo userBo = new SysUserBo();
        userBo.setUserName(bo.getOwnerUsername());
        if (!userService.checkUserNameUnique(userBo)) {
            throw new ServiceException("老板登录账号已存在");
        }
        userBo.setPhoneNumber(bo.getContactPhone());
        if (StringUtils.isNotBlank(bo.getContactPhone()) && !userService.checkPhoneUnique(userBo)) {
            throw new ServiceException("联系人手机号已存在");
        }
    }

    private SysRole requireOwnerRole() {
        SysRole role = roleMapper.lambda()
            .eq(SysRole::getRoleKey, OWNER_ROLE_KEY)
            .eq(SysRole::getStatus, SYS_USER_NORMAL)
            .one();
        if (role == null) {
            throw new ServiceException("缺少西野序商户老板角色 xiyo_owner，请先执行商户角色初始化SQL");
        }
        return role;
    }

    private String generateTenantId() {
        for (int i = 0; i < 5; i++) {
            String rawId = IdGeneratorUtil.nextId();
            String tenantId = TENANT_PREFIX + rawId.substring(Math.max(0, rawId.length() - 16));
            boolean exists = tenantProfileMapper.lambda()
                .eq(TenantProfile::getTenantId, tenantId)
                .exists();
            if (!exists) {
                return tenantId;
            }
        }
        throw new ServiceException("商户租户ID生成失败，请重试");
    }

    private Store createDefaultStore(String tenantId, PlatformMerchantRegisterBo bo) {
        Store store = new Store();
        store.setTenantId(tenantId);
        store.setStoreName(bo.getDefaultStoreName());
        store.setStoreCode(generateStoreCode(tenantId));
        store.setContactName(bo.getContactName());
        store.setContactPhone(bo.getContactPhone());
        store.setAddress(bo.getDefaultStoreAddress());
        store.setIsDefault(YES);
        store.setStatus(NORMAL);
        store.setRemark(bo.getRemark());
        storeMapper.insert(store);
        return store;
    }

    private String generateStoreCode(String tenantId) {
        for (int i = 0; i < 5; i++) {
            String rawId = IdGeneratorUtil.nextId();
            String storeCode = STORE_PREFIX + rawId.substring(Math.max(0, rawId.length() - 12));
            boolean exists = storeMapper.lambda()
                .eq(Store::getTenantId, tenantId)
                .eq(Store::getStoreCode, storeCode)
                .exists();
            if (!exists) {
                return storeCode;
            }
        }
        throw new ServiceException("默认门店编码生成失败，请重试");
    }

    private SysUserBo createOwnerUser(PlatformMerchantRegisterBo bo, Long ownerRoleId) {
        SysUserBo user = new SysUserBo();
        user.setDeptId(LoginHelper.getDeptId());
        user.setUserName(bo.getOwnerUsername());
        user.setNickName(bo.getContactName());
        user.setUserType(USER_TYPE_SYS_USER);
        user.setPhoneNumber(bo.getContactPhone());
        user.setPassword(BCrypt.hashpw(bo.getOwnerPassword()));
        user.setStatus(SYS_USER_NORMAL);
        user.setRoleIds(new Long[]{ownerRoleId});
        user.setRemark(StringUtils.blankToDefault(bo.getRemark(), "西野序商户老板账号"));
        userService.insertUser(user);
        return user;
    }

    private void createTenantProfile(String tenantId, PlatformMerchantRegisterBo bo, Long ownerUserId, Long defaultStoreId) {
        XiyoPackage selectedPackage = queryEnabledPackage(bo.getPackageCode());
        TenantProfile profile = new TenantProfile();
        profile.setTenantId(tenantId);
        profile.setMerchantName(bo.getMerchantName());
        profile.setContactName(bo.getContactName());
        profile.setContactPhone(bo.getContactPhone());
        profile.setOwnerUserId(ownerUserId);
        profile.setDefaultStoreId(defaultStoreId);
        profile.setPackageCode(bo.getPackageCode());
        profile.setPackageName(selectedPackage == null ? bo.getPackageName() : selectedPackage.getPackageName());
        profile.setExpireTime(bo.getExpireTime());
        profile.setStatus(StringUtils.blankToDefault(bo.getStatus(), NORMAL));
        profile.setRemark(bo.getRemark());
        tenantProfileMapper.insert(profile);
    }

    private void createOwnerBinding(String tenantId, Long ownerUserId, Long defaultStoreId, String remark) {
        UserTenant binding = new UserTenant();
        binding.setUserId(ownerUserId);
        binding.setTenantId(tenantId);
        binding.setStoreId(defaultStoreId);
        binding.setStaffRole("owner");
        binding.setIsOwner(YES);
        binding.setStatus(NORMAL);
        binding.setRemark(StringUtils.blankToDefault(remark, "平台开通商户时创建老板绑定"));
        userTenantMapper.insert(binding);
    }

    private void createEntitlement(String tenantId, PlatformMerchantRegisterBo bo) {
        XiyoPackage selectedPackage = queryEnabledPackage(bo.getPackageCode());
        TenantEntitlement entitlement = new TenantEntitlement();
        entitlement.setTenantId(tenantId);
        entitlement.setPackageCode(bo.getPackageCode());
        entitlement.setPackageName(selectedPackage == null ? bo.getPackageName() : selectedPackage.getPackageName());
        entitlement.setExpireTime(bo.getExpireTime());
        entitlement.setStoreLimit(selectedPackage == null ? defaultInt(bo.getStoreLimit(), 1) : defaultInt(selectedPackage.getStoreLimit(), 1));
        entitlement.setStaffLimit(selectedPackage == null ? defaultInt(bo.getStaffLimit(), 2) : defaultInt(selectedPackage.getStaffLimit(), 2));
        entitlement.setAiQuotaTotal(selectedPackage == null ? defaultInt(bo.getAiQuota(), 0) : defaultInt(selectedPackage.getAiQuota(), 0));
        entitlement.setAiQuotaUsed(0);
        entitlement.setLabelPrintQuota(selectedPackage == null ? -1 : defaultInt(selectedPackage.getLabelPrintLimit(), -1));
        entitlement.setGoodsLimit(selectedPackage == null ? -1 : defaultInt(selectedPackage.getGoodsLimit(), -1));
        entitlement.setAiInboundEnabled(YES);
        entitlement.setLabelPrintEnabled(YES);
        entitlement.setCashierEnabled(YES);
        entitlement.setStockCheckEnabled(YES);
        entitlement.setMultiStoreEnabled(defaultInt(entitlement.getStoreLimit(), 1) > 1 ? YES : "N");
        entitlement.setStaffPermissionEnabled(YES);
        entitlement.setAdvancedReportEnabled("N");
        entitlement.setDataExportEnabled("N");
        entitlement.setPrintHelperEnabled(YES);
        entitlement.setStatus(StringUtils.blankToDefault(bo.getStatus(), NORMAL));
        entitlement.setRemark(bo.getRemark());
        tenantEntitlementMapper.insert(entitlement);
    }

    private PlatformMerchantRegisterVo buildRegisterVo(String tenantId, PlatformMerchantRegisterBo bo, Long ownerUserId, Long defaultStoreId) {
        XiyoPackage selectedPackage = queryEnabledPackage(bo.getPackageCode());
        PlatformMerchantRegisterVo vo = new PlatformMerchantRegisterVo();
        vo.setTenantId(tenantId);
        vo.setMerchantName(bo.getMerchantName());
        vo.setOwnerUserId(ownerUserId);
        vo.setOwnerUsername(bo.getOwnerUsername());
        vo.setDefaultStoreId(defaultStoreId);
        vo.setDefaultStoreName(bo.getDefaultStoreName());
        vo.setPackageName(selectedPackage == null ? bo.getPackageName() : selectedPackage.getPackageName());
        vo.setExpireTime(bo.getExpireTime());
        vo.setStatus(StringUtils.blankToDefault(bo.getStatus(), NORMAL));
        return vo;
    }

    private XiyoPackage queryEnabledPackage(String packageCode) {
        if (StringUtils.isBlank(packageCode)) {
            return null;
        }
        return xiyoPackageMapper.lambda()
            .eq(XiyoPackage::getPackageCode, packageCode)
            .eq(XiyoPackage::getStatus, NORMAL)
            .one();
    }

    private TenantProfile requireTenantProfile(Long profileId) {
        TenantProfile profile = tenantProfileMapper.selectById(profileId);
        if (profile == null) {
            throw new ServiceException("商户不存在或已删除");
        }
        return profile;
    }

    private void validateStatus(String status) {
        if (StringUtils.isBlank(status)) {
            return;
        }
        if (!MERCHANT_STATUS.contains(status)) {
            throw new ServiceException("商户状态不正确");
        }
    }

    private void upsertEntitlement(String tenantId, PlatformMerchantEditBo bo) {
        TenantEntitlement entitlement = tenantEntitlementMapper.lambda()
            .eq(TenantEntitlement::getTenantId, tenantId)
            .one();
        if (entitlement == null) {
            entitlement = new TenantEntitlement();
            entitlement.setTenantId(tenantId);
            entitlement.setAiQuotaUsed(0);
            entitlement.setLabelPrintQuota(-1);
            entitlement.setGoodsLimit(-1);
            entitlement.setAiInboundEnabled(YES);
            entitlement.setLabelPrintEnabled(YES);
            entitlement.setCashierEnabled(YES);
            entitlement.setStockCheckEnabled(YES);
            entitlement.setStaffPermissionEnabled(YES);
            entitlement.setAdvancedReportEnabled("N");
            entitlement.setDataExportEnabled("N");
            entitlement.setPrintHelperEnabled(YES);
        }
        entitlement.setPackageCode(bo.getPackageCode());
        entitlement.setPackageName(bo.getPackageName());
        entitlement.setExpireTime(bo.getExpireTime());
        entitlement.setStoreLimit(defaultInt(bo.getStoreLimit(), 1));
        entitlement.setStaffLimit(defaultInt(bo.getStaffLimit(), 2));
        entitlement.setAiQuotaTotal(defaultInt(bo.getAiQuota(), 0));
        entitlement.setMultiStoreEnabled(defaultInt(bo.getStoreLimit(), 1) > 1 ? YES : "N");
        entitlement.setStatus(StringUtils.blankToDefault(bo.getStatus(), NORMAL));
        entitlement.setRemark(bo.getRemark());
        if (entitlement.getEntitlementId() == null) {
            tenantEntitlementMapper.insert(entitlement);
        } else {
            tenantEntitlementMapper.updateById(entitlement);
        }
    }

    private Integer defaultInt(Integer value, Integer defaultValue) {
        return value == null ? defaultValue : value;
    }

}
