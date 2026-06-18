package org.dromara.xiye.service.impl;

import cn.hutool.crypto.digest.BCrypt;
import lombok.RequiredArgsConstructor;
import org.dromara.common.core.domain.PageResult;
import org.dromara.common.core.exception.ServiceException;
import org.dromara.common.core.utils.StringUtils;
import org.dromara.common.mybatis.core.page.PageQuery;
import org.dromara.common.mybatis.utils.IdGeneratorUtil;
import org.dromara.common.satoken.utils.LoginHelper;
import org.dromara.system.domain.SysRole;
import org.dromara.system.domain.SysUser;
import org.dromara.system.domain.bo.SysUserBo;
import org.dromara.system.mapper.SysRoleMapper;
import org.dromara.system.mapper.SysUserMapper;
import org.dromara.system.service.ISysUserService;
import org.dromara.xiye.domain.AiRecognitionTask;
import org.dromara.xiye.domain.GoodsCategory;
import org.dromara.xiye.domain.GoodsSku;
import org.dromara.xiye.domain.GoodsSpu;
import org.dromara.xiye.domain.InboundOrder;
import org.dromara.xiye.domain.LabelPrintTask;
import org.dromara.xiye.domain.Stock;
import org.dromara.xiye.domain.StockLog;
import org.dromara.xiye.domain.Store;
import org.dromara.xiye.domain.TenantEntitlement;
import org.dromara.xiye.domain.TenantProfile;
import org.dromara.xiye.domain.UserTenant;
import org.dromara.xiye.domain.bo.MerchantDashboardQueryBo;
import org.dromara.xiye.domain.bo.MerchantGoodsFormBo;
import org.dromara.xiye.domain.bo.MerchantGoodsQueryBo;
import org.dromara.xiye.domain.bo.MerchantGoodsSkuFormBo;
import org.dromara.xiye.domain.bo.MerchantGoodsSkuSaveBo;
import org.dromara.xiye.domain.bo.MerchantStaffBo;
import org.dromara.xiye.domain.bo.MerchantStaffQueryBo;
import org.dromara.xiye.domain.bo.MerchantStoreBo;
import org.dromara.xiye.domain.bo.MerchantStoreQueryBo;
import org.dromara.xiye.domain.vo.MerchantContextVo;
import org.dromara.xiye.domain.vo.MerchantDashboardSummaryVo;
import org.dromara.xiye.domain.vo.GoodsCategoryVo;
import org.dromara.xiye.domain.vo.MerchantGoodsSkuVo;
import org.dromara.xiye.domain.vo.MerchantGoodsVo;
import org.dromara.xiye.domain.vo.MerchantStaffVo;
import org.dromara.xiye.domain.vo.MerchantStockLogVo;
import org.dromara.xiye.domain.vo.MerchantStockWarningVo;
import org.dromara.xiye.domain.vo.StoreVo;
import org.dromara.xiye.mapper.AiRecognitionTaskMapper;
import org.dromara.xiye.mapper.GoodsCategoryMapper;
import org.dromara.xiye.mapper.GoodsSkuMapper;
import org.dromara.xiye.mapper.GoodsSpuMapper;
import org.dromara.xiye.mapper.InboundOrderMapper;
import org.dromara.xiye.mapper.LabelPrintTaskMapper;
import org.dromara.xiye.mapper.StockMapper;
import org.dromara.xiye.mapper.StockLogMapper;
import org.dromara.xiye.mapper.StoreMapper;
import org.dromara.xiye.mapper.TenantEntitlementMapper;
import org.dromara.xiye.mapper.TenantProfileMapper;
import org.dromara.xiye.mapper.UserTenantMapper;
import org.dromara.xiye.service.IXiyoMerchantService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * 西野序商户端经营服务实现。
 *
 * @author Xiyo
 */
@RequiredArgsConstructor
@Service
public class XiyoMerchantServiceImpl implements IXiyoMerchantService {

    private static final String YES = "Y";
    private static final String NO = "N";
    private static final String NORMAL = "normal";
    private static final String DISABLED = "disabled";
    private static final String ON_SALE = "on_sale";
    private static final String DEFAULT_COLOR_NAME = "默认颜色";
    private static final String DEFAULT_SIZE_NAME = "均码";
    private static final String SYS_USER_NORMAL = "0";
    private static final String SYS_USER_DISABLED = "1";
    private static final String OWNER_ROLE_KEY = "xiyo_owner";
    private static final String USER_TYPE_SYS_USER = "sys_user";
    private static final Set<String> STAFF_ROLES = Set.of("manager", "cashier", "warehouse", "clerk");
    private static final DateTimeFormatter NO_FORMATTER = DateTimeFormatter.ofPattern("yyyyMMdd");

    private final UserTenantMapper userTenantMapper;
    private final StoreMapper storeMapper;
    private final TenantProfileMapper tenantProfileMapper;
    private final TenantEntitlementMapper tenantEntitlementMapper;
    private final SysUserMapper userMapper;
    private final SysRoleMapper roleMapper;
    private final ISysUserService userService;
    private final GoodsSpuMapper goodsSpuMapper;
    private final GoodsCategoryMapper goodsCategoryMapper;
    private final GoodsSkuMapper goodsSkuMapper;
    private final StockMapper stockMapper;
    private final StockLogMapper stockLogMapper;
    private final InboundOrderMapper inboundOrderMapper;
    private final AiRecognitionTaskMapper aiRecognitionTaskMapper;
    private final LabelPrintTaskMapper labelPrintTaskMapper;

    @Override
    public MerchantContextVo queryContext() {
        UserTenant binding = requireCurrentBinding();
        TenantProfile profile = queryProfile(binding.getTenantId());
        Store currentStore = requireStore(binding.getTenantId(), binding.getStoreId());
        MerchantContextVo vo = new MerchantContextVo();
        vo.setTenantId(binding.getTenantId());
        vo.setMerchantName(profile == null ? "西野序商户" : profile.getMerchantName());
        vo.setCurrentStoreId(currentStore.getStoreId());
        vo.setCurrentStoreName(currentStore.getStoreName());
        vo.setStaffRole(binding.getStaffRole());
        vo.setIsOwner(binding.getIsOwner());
        vo.setCanAllStore(isOwner(binding));
        vo.setStores(queryAccessibleStores(binding));
        return vo;
    }

    @Override
    public List<StoreVo> queryMyStores() {
        return queryAccessibleStores(requireCurrentBinding());
    }

    @Override
    public PageResult<StoreVo> queryStorePage(MerchantStoreQueryBo bo, PageQuery pageQuery) {
        UserTenant binding = requireOwnerBinding();
        List<StoreVo> stores = storeMapper.selectVoList(storeMapper.lambda()
            .eq(Store::getTenantId, binding.getTenantId())
            .likeIfText(Store::getStoreName, bo.getStoreName())
            .likeIfText(Store::getContactPhone, bo.getContactPhone())
            .eqIfText(Store::getStatus, bo.getStatus())
            .orderByDesc(Store::getIsDefault)
            .orderByAsc(Store::getCreateTime)
            .getWrapper());
        return page(stores, pageQuery);
    }

    @Override
    public StoreVo queryStore(Long storeId) {
        UserTenant binding = requireCurrentBinding();
        validateStoreAccess(binding, storeId);
        return storeMapper.selectVoById(storeId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean addStore(MerchantStoreBo bo) {
        UserTenant binding = requireOwnerBinding();
        validateStoreLimit(binding.getTenantId());
        Store store = new Store();
        store.setTenantId(binding.getTenantId());
        store.setStoreName(bo.getStoreName());
        store.setStoreCode(generateStoreCode(binding.getTenantId()));
        store.setContactName(bo.getContactName());
        store.setContactPhone(bo.getContactPhone());
        store.setAddress(bo.getAddress());
        store.setIsDefault(NO);
        store.setStatus(StringUtils.blankToDefault(bo.getStatus(), NORMAL));
        store.setRemark(bo.getRemark());
        return storeMapper.insert(store) > 0;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean updateStore(Long storeId, MerchantStoreBo bo) {
        UserTenant binding = requireOwnerBinding();
        Store store = requireStore(binding.getTenantId(), storeId);
        store.setStoreName(bo.getStoreName());
        store.setContactName(bo.getContactName());
        store.setContactPhone(bo.getContactPhone());
        store.setAddress(bo.getAddress());
        store.setStatus(StringUtils.blankToDefault(bo.getStatus(), store.getStatus()));
        store.setRemark(bo.getRemark());
        if (DISABLED.equals(store.getStatus()) && YES.equals(store.getIsDefault())) {
            throw new ServiceException("默认门店不能停用");
        }
        return storeMapper.updateById(store) > 0;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean updateStoreStatus(Long storeId, String status) {
        UserTenant binding = requireOwnerBinding();
        if (!NORMAL.equals(status) && !DISABLED.equals(status)) {
            throw new ServiceException("门店状态不正确");
        }
        Store store = requireStore(binding.getTenantId(), storeId);
        if (DISABLED.equals(status) && YES.equals(store.getIsDefault())) {
            throw new ServiceException("默认门店不能停用");
        }
        return storeMapper.lambda()
            .set(Store::getStatus, status)
            .eq(Store::getTenantId, binding.getTenantId())
            .eq(Store::getStoreId, storeId)
            .update();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean setDefaultStore(Long storeId) {
        UserTenant binding = requireOwnerBinding();
        Store store = requireStore(binding.getTenantId(), storeId);
        if (!NORMAL.equals(store.getStatus())) {
            throw new ServiceException("停用门店不能设置为默认门店");
        }
        storeMapper.lambda()
            .set(Store::getIsDefault, NO)
            .eq(Store::getTenantId, binding.getTenantId())
            .update();
        return storeMapper.lambda()
            .set(Store::getIsDefault, YES)
            .eq(Store::getTenantId, binding.getTenantId())
            .eq(Store::getStoreId, storeId)
            .update();
    }

    @Override
    public PageResult<MerchantStaffVo> queryStaffPage(MerchantStaffQueryBo bo, PageQuery pageQuery) {
        UserTenant binding = requireOwnerBinding();
        List<MerchantStaffVo> rows = queryStaffRows(binding.getTenantId(), bo);
        return page(rows, pageQuery);
    }

    @Override
    public MerchantStaffVo queryStaff(Long userId) {
        UserTenant binding = requireOwnerBinding();
        return queryStaffRows(binding.getTenantId(), new MerchantStaffQueryBo()).stream()
            .filter(item -> Objects.equals(item.getUserId(), userId))
            .findFirst()
            .orElseThrow(() -> new ServiceException("员工不存在或不属于当前商户"));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean addStaff(MerchantStaffBo bo) {
        UserTenant binding = requireOwnerBinding();
        validateStaffRole(bo.getStaffRole());
        validateStaffLimit(binding.getTenantId());
        requireStore(binding.getTenantId(), bo.getStoreId());
        SysUserBo user = new SysUserBo();
        user.setDeptId(LoginHelper.getDeptId());
        user.setUserName(bo.getUserName());
        user.setNickName(bo.getNickName());
        user.setUserType(USER_TYPE_SYS_USER);
        user.setPhoneNumber(bo.getPhoneNumber());
        user.setPassword(BCrypt.hashpw(StringUtils.blankToDefault(bo.getPassword(), "Xiyo@123456")));
        user.setStatus(toSysUserStatus(StringUtils.blankToDefault(bo.getStatus(), NORMAL)));
        user.setRoleIds(new Long[]{requireOwnerRoleId()});
        user.setRemark(StringUtils.blankToDefault(bo.getRemark(), "西野序商户员工账号"));
        if (!userService.checkUserNameUnique(user)) {
            throw new ServiceException("登录账号已存在");
        }
        if (StringUtils.isNotBlank(bo.getPhoneNumber()) && !userService.checkPhoneUnique(user)) {
            throw new ServiceException("手机号已存在");
        }
        userService.insertUser(user);
        UserTenant userTenant = new UserTenant();
        userTenant.setUserId(user.getUserId());
        userTenant.setTenantId(binding.getTenantId());
        userTenant.setStoreId(bo.getStoreId());
        userTenant.setStaffRole(bo.getStaffRole());
        userTenant.setIsOwner(NO);
        userTenant.setStatus(StringUtils.blankToDefault(bo.getStatus(), NORMAL));
        userTenant.setRemark(bo.getRemark());
        return userTenantMapper.insert(userTenant) > 0;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean updateStaff(Long userId, MerchantStaffBo bo) {
        UserTenant binding = requireOwnerBinding();
        UserTenant staffBinding = requireStaffBinding(binding.getTenantId(), userId);
        if (YES.equals(staffBinding.getIsOwner())) {
            throw new ServiceException("老板账号不能在商户端编辑");
        }
        validateStaffRole(bo.getStaffRole());
        requireStore(binding.getTenantId(), bo.getStoreId());
        SysUser user = new SysUser();
        user.setUserId(userId);
        user.setNickName(bo.getNickName());
        user.setPhoneNumber(bo.getPhoneNumber());
        user.setRemark(bo.getRemark());
        userMapper.updateById(user);
        staffBinding.setStoreId(bo.getStoreId());
        staffBinding.setStaffRole(bo.getStaffRole());
        staffBinding.setStatus(StringUtils.blankToDefault(bo.getStatus(), staffBinding.getStatus()));
        staffBinding.setRemark(bo.getRemark());
        userTenantMapper.updateById(staffBinding);
        userService.updateUserStatus(userId, toSysUserStatus(staffBinding.getStatus()));
        return true;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean updateStaffStatus(Long userId, String status) {
        UserTenant binding = requireOwnerBinding();
        UserTenant staffBinding = requireStaffBinding(binding.getTenantId(), userId);
        if (YES.equals(staffBinding.getIsOwner())) {
            throw new ServiceException("不能禁用老板账号");
        }
        if (!NORMAL.equals(status) && !DISABLED.equals(status)) {
            throw new ServiceException("员工状态不正确");
        }
        staffBinding.setStatus(status);
        userTenantMapper.updateById(staffBinding);
        userService.updateUserStatus(userId, toSysUserStatus(status));
        return true;
    }

    @Override
    public Boolean resetStaffPassword(Long userId, String password) {
        UserTenant binding = requireOwnerBinding();
        UserTenant staffBinding = requireStaffBinding(binding.getTenantId(), userId);
        if (YES.equals(staffBinding.getIsOwner())) {
            throw new ServiceException("老板账号密码请在平台总后台重置");
        }
        return userService.resetUserPwd(userId, BCrypt.hashpw(password)) > 0;
    }

    @Override
    public MerchantDashboardSummaryVo queryDashboardSummary(MerchantDashboardQueryBo bo) {
        UserTenant binding = requireCurrentBinding();
        StoreScope scope = resolveStoreScope(binding, bo.getStoreId(), Boolean.TRUE.equals(bo.getAllStore()));
        MerchantDashboardSummaryVo vo = new MerchantDashboardSummaryVo();
        vo.setCurrentStoreId(scope.currentStoreId());
        vo.setCurrentStoreName(scope.currentStoreName());
        vo.setTodayInboundQty(sumTodayInboundQty(binding.getTenantId(), scope.storeIds()));
        vo.setSkuCount(toInt(goodsSkuMapper.lambda()
            .eq(GoodsSku::getTenantId, binding.getTenantId())
            .eq(GoodsSku::getStatus, NORMAL)
            .count()));
        fillStockStats(vo, binding.getTenantId(), scope.storeIds());
        vo.setAiTodayRecognizeCount(toInt(aiRecognitionTaskMapper.lambda()
            .eq(AiRecognitionTask::getTenantId, binding.getTenantId())
            .in(AiRecognitionTask::getStoreId, scope.storeIds())
            .ge(AiRecognitionTask::getCreateTime, LocalDate.now().atStartOfDay())
            .count()));
        vo.setAiRemainQuota(queryAiRemainQuota(binding.getTenantId()));
        vo.setTodayLabelPrintCount(sumTodayLabelPrintQty(binding.getTenantId(), scope.storeIds()));
        vo.getSources().put("sales", "not_ready");
        vo.getSources().put("stockCheck", "not_ready");
        vo.getSources().put("printer", "not_ready");
        vo.getSources().put("ai", "real");
        vo.getSources().put("inbound", "real");
        vo.getSources().put("stock", "real");
        vo.getSources().put("labelPrint", "real");
        return vo;
    }

    @Override
    public PageResult<MerchantGoodsVo> queryGoodsPage(MerchantGoodsQueryBo bo, PageQuery pageQuery) {
        List<MerchantGoodsVo> rows = queryGoodsRows(bo);
        return page(rows, pageQuery);
    }

    @Override
    public MerchantGoodsVo queryGoodsDetail(Long spuId, MerchantGoodsQueryBo bo) {
        return queryGoodsRows(bo).stream()
            .filter(item -> Objects.equals(item.getSpuId(), spuId))
            .findFirst()
            .orElseThrow(() -> new ServiceException("商品不存在或不属于当前商户"));
    }

    @Override
    public List<GoodsCategoryVo> queryGoodsCategories() {
        UserTenant binding = requireCurrentBinding();
        return goodsCategoryMapper.selectVoList(goodsCategoryMapper.lambda()
            .eq(GoodsCategory::getTenantId, binding.getTenantId())
            .eq(GoodsCategory::getStatus, NORMAL)
            .orderByAsc(GoodsCategory::getAncestors)
            .orderByAsc(GoodsCategory::getOrderNum)
            .orderByAsc(GoodsCategory::getCategoryId)
            .getWrapper());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long addGoods(MerchantGoodsFormBo bo) {
        UserTenant binding = requireCurrentBinding();
        validGoodsForm(binding.getTenantId(), bo);
        GoodsSpu spu = new GoodsSpu();
        spu.setTenantId(binding.getTenantId());
        spu.setStatus(StringUtils.blankToDefault(bo.getStatus(), ON_SALE));
        applyGoodsForm(spu, bo);
        goodsSpuMapper.insert(spu);
        return spu.getSpuId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean updateGoods(Long spuId, MerchantGoodsFormBo bo) {
        UserTenant binding = requireCurrentBinding();
        GoodsSpu spu = requireGoodsSpu(binding.getTenantId(), spuId);
        validGoodsForm(binding.getTenantId(), bo);
        applyGoodsForm(spu, bo);
        spu.setStatus(StringUtils.blankToDefault(bo.getStatus(), spu.getStatus()));
        return goodsSpuMapper.updateById(spu) > 0;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean updateGoodsStatus(Long spuId, String status) {
        UserTenant binding = requireCurrentBinding();
        if (!ON_SALE.equals(status) && !DISABLED.equals(status)) {
            throw new ServiceException("商品状态不正确");
        }
        GoodsSpu spu = requireGoodsSpu(binding.getTenantId(), spuId);
        spu.setStatus(status);
        return goodsSpuMapper.updateById(spu) > 0;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean saveGoodsSkus(Long spuId, MerchantGoodsSkuSaveBo bo) {
        UserTenant binding = requireCurrentBinding();
        requireGoodsSpu(binding.getTenantId(), spuId);
        validSkuForms(bo.getSkuList());

        List<GoodsSku> exists = goodsSkuMapper.lambda()
            .eq(GoodsSku::getTenantId, binding.getTenantId())
            .eq(GoodsSku::getSpuId, spuId)
            .list();
        Map<Long, GoodsSku> existsById = exists.stream()
            .collect(Collectors.toMap(GoodsSku::getSkuId, Function.identity(), (a, b) -> a));
        Map<String, GoodsSku> existsBySpec = exists.stream()
            .collect(Collectors.toMap(this::buildSkuSpecKey, Function.identity(), (a, b) -> a, LinkedHashMap::new));

        LinkedHashSet<Long> keepSkuIds = new LinkedHashSet<>();
        for (MerchantGoodsSkuFormBo item : bo.getSkuList()) {
            GoodsSku sku = null;
            if (item.getSkuId() != null) {
                sku = existsById.get(item.getSkuId());
                if (sku == null) {
                    throw new ServiceException("存在不属于当前商品的 SKU，无法保存");
                }
            }
            String specKey = buildSkuSpecKey(item.getColorName(), item.getSizeName());
            if (sku == null) {
                GoodsSku matched = existsBySpec.get(specKey);
                if (matched != null && !keepSkuIds.contains(matched.getSkuId())) {
                    sku = matched;
                }
            }
            if (sku == null) {
                sku = new GoodsSku();
                sku.setTenantId(binding.getTenantId());
                sku.setSpuId(spuId);
                sku.setSkuCode(generateSkuCode(binding.getTenantId()));
                sku.setBarcode(generateBarcode(binding.getTenantId()));
                sku.setStatus(StringUtils.blankToDefault(item.getStatus(), NORMAL));
                applySkuForm(sku, item);
                goodsSkuMapper.insert(sku);
                keepSkuIds.add(sku.getSkuId());
                continue;
            }
            applySkuForm(sku, item);
            sku.setStatus(StringUtils.blankToDefault(item.getStatus(), sku.getStatus()));
            goodsSkuMapper.updateById(sku);
            keepSkuIds.add(sku.getSkuId());
        }

        List<GoodsSku> needDelete = exists.stream()
            .filter(item -> !keepSkuIds.contains(item.getSkuId()))
            .toList();
        if (!needDelete.isEmpty()) {
            validSkuDelete(binding.getTenantId(), needDelete);
            goodsSkuMapper.deleteByIds(needDelete.stream().map(GoodsSku::getSkuId).toList());
        }
        return true;
    }

    @Override
    public PageResult<MerchantGoodsSkuVo> queryGoodsSkuPage(MerchantGoodsQueryBo bo, PageQuery pageQuery) {
        List<MerchantGoodsSkuVo> rows = queryGoodsRows(bo).stream()
            .flatMap(goods -> goods.getSkus().stream().peek(sku -> {
                sku.setGoodsName(goods.getGoodsName());
                sku.setStyleNo(goods.getStyleNo());
                sku.setCategoryName(goods.getCategoryName());
            }))
            .filter(item -> matchSkuKeyword(item, StringUtils.trimToEmpty(bo.getKeyword())))
            .filter(item -> StringUtils.isBlank(bo.getStockStatus()) || bo.getStockStatus().equals(resolveSkuStockStatus(item)))
            .sorted(Comparator.comparing(MerchantGoodsSkuVo::getSkuId).reversed())
            .toList();
        return page(rows, pageQuery);
    }

    @Override
    public PageResult<MerchantStockLogVo> queryStockLogPage(MerchantGoodsQueryBo bo, PageQuery pageQuery) {
        UserTenant binding = requireCurrentBinding();
        StoreScope scope = resolveStoreScope(binding, bo.getStoreId(), Boolean.TRUE.equals(bo.getAllStore()));
        List<StockLog> logs = stockLogMapper.lambda()
            .eq(StockLog::getTenantId, binding.getTenantId())
            .in(StockLog::getStoreId, scope.storeIds())
            .orderByDesc(StockLog::getCreateTime)
            .list();
        if (logs.isEmpty()) {
            return PageResult.build(List.of(), 0);
        }
        Map<Long, GoodsSku> skuMap = querySkuMap(binding.getTenantId(), logs.stream().map(StockLog::getSkuId).filter(Objects::nonNull).distinct().toList());
        Map<Long, GoodsSpu> spuMap = querySpuMap(binding.getTenantId(), skuMap.values().stream().map(GoodsSku::getSpuId).filter(Objects::nonNull).distinct().toList());
        Map<Long, Store> storeMap = storeMapper.selectBatchIds(logs.stream().map(StockLog::getStoreId).filter(Objects::nonNull).distinct().toList())
            .stream()
            .collect(Collectors.toMap(Store::getStoreId, Function.identity(), (a, b) -> a));
        String keyword = StringUtils.trimToEmpty(bo.getKeyword());
        List<MerchantStockLogVo> rows = logs.stream()
            .map(log -> buildStockLogVo(log, skuMap.get(log.getSkuId()), spuMap, storeMap.get(log.getStoreId())))
            .filter(item -> matchStockLogKeyword(item, keyword))
            .toList();
        return page(rows, pageQuery);
    }

    @Override
    public List<MerchantStockWarningVo> queryStockWarnings(MerchantGoodsQueryBo bo) {
        return queryGoodsRows(bo).stream()
            .flatMap(goods -> goods.getSkus().stream()
                .map(sku -> buildStockWarningVo(goods, sku))
                .filter(Objects::nonNull))
            .toList();
    }

    private List<MerchantGoodsVo> queryGoodsRows(MerchantGoodsQueryBo bo) {
        UserTenant binding = requireCurrentBinding();
        StoreScope scope = resolveStoreScope(binding, bo.getStoreId(), Boolean.TRUE.equals(bo.getAllStore()));
        String keyword = StringUtils.trimToEmpty(bo.getKeyword());
        List<GoodsSpu> spuRows = goodsSpuMapper.lambda()
            .eq(GoodsSpu::getTenantId, binding.getTenantId())
            .eqIfPresent(GoodsSpu::getCategoryId, bo.getCategoryId())
            .list();
        if (spuRows.isEmpty()) {
            return List.of();
        }
        List<Long> spuIds = spuRows.stream().map(GoodsSpu::getSpuId).toList();
        List<GoodsSku> skuRows = goodsSkuMapper.lambda()
            .eq(GoodsSku::getTenantId, binding.getTenantId())
            .in(GoodsSku::getSpuId, spuIds)
            .list();
        Map<Long, List<GoodsSku>> skuMap = skuRows.stream().collect(Collectors.groupingBy(GoodsSku::getSpuId));
        Map<Long, List<Stock>> stockMap = skuRows.isEmpty()
            ? Map.of()
            : stockMapper.lambda()
                .eq(Stock::getTenantId, binding.getTenantId())
                .in(Stock::getStoreId, scope.storeIds())
                .in(Stock::getSkuId, skuRows.stream().map(GoodsSku::getSkuId).toList())
                .list()
                .stream()
                .collect(Collectors.groupingBy(Stock::getSkuId));
        Map<Long, String> categoryMap = queryCategoryNameMap(binding.getTenantId(), spuRows);
        return spuRows.stream()
            .map(spu -> buildMerchantGoodsVo(spu, spu.getCategoryId() == null ? null : categoryMap.get(spu.getCategoryId()), skuMap.getOrDefault(spu.getSpuId(), List.of()), stockMap))
            .filter(item -> matchGoodsKeyword(item, keyword))
            .filter(item -> StringUtils.isBlank(bo.getStockStatus()) || bo.getStockStatus().equals(item.getStockStatus()))
            .sorted(Comparator.comparing(MerchantGoodsVo::getSpuId).reversed())
            .toList();
    }

    private Map<Long, String> queryCategoryNameMap(String tenantId, List<GoodsSpu> spuRows) {
        List<Long> categoryIds = spuRows.stream().map(GoodsSpu::getCategoryId).filter(Objects::nonNull).distinct().toList();
        if (categoryIds.isEmpty()) {
            return Map.of();
        }
        return goodsCategoryMapper.lambda()
            .eq(GoodsCategory::getTenantId, tenantId)
            .in(GoodsCategory::getCategoryId, categoryIds)
            .list()
            .stream()
            .collect(Collectors.toMap(GoodsCategory::getCategoryId, GoodsCategory::getCategoryName, (a, b) -> a));
    }

    private MerchantGoodsVo buildMerchantGoodsVo(GoodsSpu spu, String categoryName, List<GoodsSku> skus, Map<Long, List<Stock>> stockMap) {
        MerchantGoodsVo vo = new MerchantGoodsVo();
        vo.setSpuId(spu.getSpuId());
        vo.setGoodsName(spu.getGoodsName());
        vo.setStyleNo(spu.getStyleNo());
        vo.setCategoryId(spu.getCategoryId());
        vo.setCategoryName(StringUtils.blankToDefault(categoryName, "未分类"));
        vo.setBrand(spu.getBrand());
        vo.setSeason(spu.getSeason());
        vo.setGoodsYear(spu.getGoodsYear());
        vo.setMainImage(spu.getMainImage());
        vo.setStatus(spu.getStatus());
        vo.setRemark(spu.getRemark());
        vo.setSkuCount(skus.size());
        List<MerchantGoodsSkuVo> skuVos = skus.stream()
            .map(sku -> buildMerchantGoodsSkuVo(sku, stockMap.getOrDefault(sku.getSkuId(), List.of())))
            .toList();
        vo.setSkus(skuVos);
        vo.setTotalStock(skuVos.stream().map(MerchantGoodsSkuVo::getCurrentQty).filter(Objects::nonNull).reduce(0, Integer::sum));
        vo.setLockedStock(skuVos.stream().map(MerchantGoodsSkuVo::getLockedQty).filter(Objects::nonNull).reduce(0, Integer::sum));
        vo.setAvailableStock(skuVos.stream().map(MerchantGoodsSkuVo::getAvailableQty).filter(Objects::nonNull).reduce(0, Integer::sum));
        vo.setWarningSkuCount(toInt(skuVos.stream()
            .filter(item -> item.getWarnStock() != null && defaultInt(item.getCurrentQty()) <= item.getWarnStock())
            .count()));
        skuVos.stream().map(MerchantGoodsSkuVo::getSalePrice).filter(Objects::nonNull).min(BigDecimal::compareTo).ifPresent(vo::setMinSalePrice);
        skuVos.stream().map(MerchantGoodsSkuVo::getSalePrice).filter(Objects::nonNull).max(BigDecimal::compareTo).ifPresent(vo::setMaxSalePrice);
        skuVos.stream().map(MerchantGoodsSkuVo::getTagPrice).filter(Objects::nonNull).min(BigDecimal::compareTo).ifPresent(vo::setMinTagPrice);
        skuVos.stream().map(MerchantGoodsSkuVo::getTagPrice).filter(Objects::nonNull).max(BigDecimal::compareTo).ifPresent(vo::setMaxTagPrice);
        vo.setStockStatus(resolveStockStatus(vo));
        return vo;
    }

    private MerchantGoodsSkuVo buildMerchantGoodsSkuVo(GoodsSku sku, List<Stock> stocks) {
        MerchantGoodsSkuVo vo = new MerchantGoodsSkuVo();
        vo.setSkuId(sku.getSkuId());
        vo.setSpuId(sku.getSpuId());
        vo.setSkuCode(sku.getSkuCode());
        vo.setBarcode(sku.getBarcode());
        vo.setColorName(sku.getColorName());
        vo.setSizeName(sku.getSizeName());
        vo.setCostPrice(sku.getCostPrice());
        vo.setSalePrice(sku.getSalePrice());
        vo.setTagPrice(sku.getTagPrice());
        vo.setWarnStock(sku.getWarnStock());
        vo.setStatus(sku.getStatus());
        int currentQty = stocks.stream().map(Stock::getCurrentQty).filter(Objects::nonNull).reduce(0, Integer::sum);
        int lockedQty = stocks.stream().map(Stock::getLockedQty).filter(Objects::nonNull).reduce(0, Integer::sum);
        vo.setCurrentQty(currentQty);
        vo.setLockedQty(lockedQty);
        vo.setAvailableQty(Math.max(0, currentQty - lockedQty));
        return vo;
    }

    private MerchantStockLogVo buildStockLogVo(StockLog log, GoodsSku sku, Map<Long, GoodsSpu> spuMap, Store store) {
        GoodsSpu spu = sku == null ? null : spuMap.get(sku.getSpuId());
        MerchantStockLogVo vo = new MerchantStockLogVo();
        vo.setLogId(log.getLogId());
        vo.setStoreId(log.getStoreId());
        vo.setStoreName(store == null ? "" : store.getStoreName());
        vo.setSkuId(log.getSkuId());
        vo.setSpuId(spu == null ? null : spu.getSpuId());
        vo.setGoodsName(spu == null ? "" : spu.getGoodsName());
        vo.setStyleNo(spu == null ? "" : spu.getStyleNo());
        vo.setSkuCode(sku == null ? "" : sku.getSkuCode());
        vo.setBarcode(sku == null ? "" : sku.getBarcode());
        vo.setColorName(sku == null ? "" : sku.getColorName());
        vo.setSizeName(sku == null ? "" : sku.getSizeName());
        vo.setFlowType(log.getFlowType());
        vo.setBizType(log.getBizType());
        vo.setBizId(log.getBizId());
        vo.setBizNo(log.getBizNo());
        vo.setBeforeQty(log.getBeforeQty());
        vo.setChangeQty(log.getChangeQty());
        vo.setAfterQty(log.getAfterQty());
        vo.setOperatorId(log.getOperatorId());
        vo.setCreateTime(log.getCreateTime());
        vo.setRemark(log.getRemark());
        return vo;
    }

    private MerchantStockWarningVo buildStockWarningVo(MerchantGoodsVo goods, MerchantGoodsSkuVo sku) {
        String warningType = resolveSkuStockStatus(sku);
        if (!"low".equals(warningType) && !"zero".equals(warningType)) {
            return null;
        }
        MerchantStockWarningVo vo = new MerchantStockWarningVo();
        vo.setSpuId(goods.getSpuId());
        vo.setSkuId(sku.getSkuId());
        vo.setWarningType(warningType);
        vo.setGoodsName(goods.getGoodsName());
        vo.setStyleNo(goods.getStyleNo());
        vo.setSkuCode(sku.getSkuCode());
        vo.setBarcode(sku.getBarcode());
        vo.setColorName(sku.getColorName());
        vo.setSizeName(sku.getSizeName());
        vo.setCurrentQty(sku.getCurrentQty());
        vo.setWarnStock(sku.getWarnStock());
        vo.setSuggestion("zero".equals(warningType) ? "当前 SKU 已无库存，建议尽快补货或暂停销售。" : "当前 SKU 低于预警库存，建议关注补货。");
        return vo;
    }

    private void validGoodsForm(String tenantId, MerchantGoodsFormBo bo) {
        if (bo == null) {
            throw new ServiceException("商品信息不能为空");
        }
        if (bo.getCategoryId() != null) {
            long count = goodsCategoryMapper.lambda()
                .eq(GoodsCategory::getTenantId, tenantId)
                .eq(GoodsCategory::getCategoryId, bo.getCategoryId())
                .count();
            if (count == 0) {
                throw new ServiceException("商品分类不存在或不属于当前商户");
            }
        }
    }

    private void applyGoodsForm(GoodsSpu spu, MerchantGoodsFormBo bo) {
        spu.setCategoryId(bo.getCategoryId());
        spu.setGoodsName(StringUtils.trim(bo.getGoodsName()));
        spu.setStyleNo(StringUtils.trim(bo.getStyleNo()));
        spu.setBrand(StringUtils.trimToNull(bo.getBrand()));
        spu.setSeason(StringUtils.trimToNull(bo.getSeason()));
        spu.setGoodsYear(StringUtils.trimToNull(bo.getGoodsYear()));
        spu.setMainImage(bo.getMainImage());
        spu.setRemark(StringUtils.trimToNull(bo.getRemark()));
    }

    private void validSkuForms(List<MerchantGoodsSkuFormBo> skuList) {
        Map<String, Integer> specCounter = new HashMap<>();
        for (MerchantGoodsSkuFormBo item : skuList) {
            String specKey = buildSkuSpecKey(item.getColorName(), item.getSizeName());
            specCounter.merge(specKey, 1, Integer::sum);
            if (specCounter.get(specKey) > 1) {
                throw new ServiceException("存在重复的颜色尺码组合，请检查后重试");
            }
        }
    }

    private void applySkuForm(GoodsSku sku, MerchantGoodsSkuFormBo bo) {
        sku.setColorName(normalizeColorName(bo.getColorName()));
        sku.setSizeName(normalizeSizeName(bo.getSizeName()));
        sku.setCostPrice(defaultAmount(bo.getCostPrice()));
        sku.setSalePrice(defaultAmount(bo.getSalePrice()));
        sku.setTagPrice(defaultAmount(bo.getTagPrice()));
        sku.setWarnStock(bo.getWarnStock() == null ? 0 : bo.getWarnStock());
        sku.setRemark(StringUtils.trimToNull(bo.getRemark()));
    }

    private void validSkuDelete(String tenantId, List<GoodsSku> needDelete) {
        List<Long> skuIds = needDelete.stream().map(GoodsSku::getSkuId).toList();
        List<Stock> stocks = stockMapper.lambda()
            .eq(Stock::getTenantId, tenantId)
            .in(Stock::getSkuId, skuIds)
            .list();
        boolean hasStock = stocks.stream()
            .anyMatch(item -> defaultInt(item.getCurrentQty()) > 0 || defaultInt(item.getLockedQty()) > 0);
        if (hasStock) {
            throw new ServiceException("存在库存的 SKU 不允许删除，请先处理库存后再调整规格");
        }
    }

    private String resolveStockStatus(MerchantGoodsVo goods) {
        if (DISABLED.equals(goods.getStatus())) {
            return "disabled";
        }
        if (defaultInt(goods.getTotalStock()) <= 0) {
            return "zero";
        }
        if (defaultInt(goods.getWarningSkuCount()) > 0) {
            return "low";
        }
        return NORMAL;
    }

    private String resolveSkuStockStatus(MerchantGoodsSkuVo sku) {
        if (DISABLED.equals(sku.getStatus())) {
            return "disabled";
        }
        if (defaultInt(sku.getCurrentQty()) <= 0) {
            return "zero";
        }
        if (sku.getWarnStock() != null && defaultInt(sku.getCurrentQty()) <= sku.getWarnStock()) {
            return "low";
        }
        return NORMAL;
    }

    private boolean matchGoodsKeyword(MerchantGoodsVo goods, String keyword) {
        if (StringUtils.isBlank(keyword)) {
            return true;
        }
        if (StringUtils.contains(goods.getGoodsName(), keyword) || StringUtils.contains(goods.getStyleNo(), keyword)) {
            return true;
        }
        return goods.getSkus().stream().anyMatch(sku ->
            StringUtils.contains(sku.getBarcode(), keyword)
                || StringUtils.contains(sku.getSkuCode(), keyword)
                || StringUtils.contains(sku.getColorName(), keyword)
                || StringUtils.contains(sku.getSizeName(), keyword));
    }

    private boolean matchSkuKeyword(MerchantGoodsSkuVo sku, String keyword) {
        return StringUtils.isBlank(keyword)
            || StringUtils.contains(sku.getGoodsName(), keyword)
            || StringUtils.contains(sku.getStyleNo(), keyword)
            || StringUtils.contains(sku.getBarcode(), keyword)
            || StringUtils.contains(sku.getSkuCode(), keyword)
            || StringUtils.contains(sku.getColorName(), keyword)
            || StringUtils.contains(sku.getSizeName(), keyword);
    }

    private boolean matchStockLogKeyword(MerchantStockLogVo log, String keyword) {
        return StringUtils.isBlank(keyword)
            || StringUtils.contains(log.getGoodsName(), keyword)
            || StringUtils.contains(log.getStyleNo(), keyword)
            || StringUtils.contains(log.getBarcode(), keyword)
            || StringUtils.contains(log.getSkuCode(), keyword)
            || StringUtils.contains(log.getBizNo(), keyword);
    }

    private Map<Long, GoodsSku> querySkuMap(String tenantId, List<Long> skuIds) {
        if (skuIds.isEmpty()) {
            return Map.of();
        }
        return goodsSkuMapper.lambda()
            .eq(GoodsSku::getTenantId, tenantId)
            .in(GoodsSku::getSkuId, skuIds)
            .list()
            .stream()
            .collect(Collectors.toMap(GoodsSku::getSkuId, Function.identity(), (a, b) -> a));
    }

    private Map<Long, GoodsSpu> querySpuMap(String tenantId, List<Long> spuIds) {
        if (spuIds.isEmpty()) {
            return Map.of();
        }
        return goodsSpuMapper.lambda()
            .eq(GoodsSpu::getTenantId, tenantId)
            .in(GoodsSpu::getSpuId, spuIds)
            .list()
            .stream()
            .collect(Collectors.toMap(GoodsSpu::getSpuId, Function.identity(), (a, b) -> a));
    }

    private GoodsSpu requireGoodsSpu(String tenantId, Long spuId) {
        GoodsSpu spu = goodsSpuMapper.lambda()
            .eq(GoodsSpu::getTenantId, tenantId)
            .eq(GoodsSpu::getSpuId, spuId)
            .one();
        if (spu == null) {
            throw new ServiceException("商品不存在或不属于当前商户");
        }
        return spu;
    }

    private UserTenant requireCurrentBinding() {
        Long userId = LoginHelper.getUserId();
        UserTenant binding = userTenantMapper.lambda()
            .eq(UserTenant::getUserId, userId)
            .eq(UserTenant::getStatus, NORMAL)
            .one();
        if (binding == null || StringUtils.isBlank(binding.getTenantId())) {
            throw new ServiceException("当前账号未绑定西野序商户，请联系平台开通");
        }
        if (binding.getStoreId() == null) {
            Store defaultStore = queryDefaultStore(binding.getTenantId());
            if (defaultStore == null) {
                throw new ServiceException("当前商户未配置默认门店");
            }
            binding.setStoreId(defaultStore.getStoreId());
        }
        return binding;
    }

    private UserTenant requireOwnerBinding() {
        UserTenant binding = requireCurrentBinding();
        if (!isOwner(binding)) {
            throw new ServiceException("仅商户老板可以执行该操作");
        }
        return binding;
    }

    private boolean isOwner(UserTenant binding) {
        return YES.equals(binding.getIsOwner()) || "owner".equals(binding.getStaffRole());
    }

    private List<StoreVo> queryAccessibleStores(UserTenant binding) {
        if (isOwner(binding)) {
            return storeMapper.selectVoList(storeMapper.lambda()
                .eq(Store::getTenantId, binding.getTenantId())
                .eq(Store::getStatus, NORMAL)
                .orderByDesc(Store::getIsDefault)
                .orderByAsc(Store::getCreateTime)
                .getWrapper());
        }
        StoreVo store = storeMapper.selectVoById(binding.getStoreId());
        return store == null ? List.of() : List.of(store);
    }

    private StoreScope resolveStoreScope(UserTenant binding, Long requestStoreId, boolean allStore) {
        if (allStore) {
            if (!isOwner(binding)) {
                throw new ServiceException("当前账号无权查看全部门店");
            }
            List<Store> stores = storeMapper.lambda()
                .eq(Store::getTenantId, binding.getTenantId())
                .eq(Store::getStatus, NORMAL)
                .list();
            List<Long> storeIds = stores.stream().map(Store::getStoreId).toList();
            return new StoreScope(null, "全部门店", storeIds);
        }
        Long storeId = requestStoreId == null ? binding.getStoreId() : requestStoreId;
        Store store = validateStoreAccess(binding, storeId);
        return new StoreScope(store.getStoreId(), store.getStoreName(), List.of(store.getStoreId()));
    }

    private Store validateStoreAccess(UserTenant binding, Long storeId) {
        Store store = requireStore(binding.getTenantId(), storeId);
        if (!isOwner(binding) && !Objects.equals(binding.getStoreId(), storeId)) {
            throw new ServiceException("当前账号无权访问该门店");
        }
        return store;
    }

    private Store requireStore(String tenantId, Long storeId) {
        if (storeId == null) {
            throw new ServiceException("门店不能为空");
        }
        Store store = storeMapper.lambda()
            .eq(Store::getTenantId, tenantId)
            .eq(Store::getStoreId, storeId)
            .one();
        if (store == null) {
            throw new ServiceException("门店不存在或不属于当前商户");
        }
        return store;
    }

    private Store queryDefaultStore(String tenantId) {
        return storeMapper.lambda()
            .eq(Store::getTenantId, tenantId)
            .eq(Store::getIsDefault, YES)
            .one();
    }

    private TenantProfile queryProfile(String tenantId) {
        return tenantProfileMapper.lambda()
            .eq(TenantProfile::getTenantId, tenantId)
            .one();
    }

    private void validateStoreLimit(String tenantId) {
        TenantEntitlement entitlement = queryEntitlement(tenantId);
        int limit = entitlement == null || entitlement.getStoreLimit() == null ? 1 : entitlement.getStoreLimit();
        if (limit != -1 && storeMapper.lambda().eq(Store::getTenantId, tenantId).count() >= limit) {
            throw new ServiceException("门店数量已达到当前套餐上限");
        }
    }

    private void validateStaffLimit(String tenantId) {
        TenantEntitlement entitlement = queryEntitlement(tenantId);
        int limit = entitlement == null || entitlement.getStaffLimit() == null ? 2 : entitlement.getStaffLimit();
        if (limit != -1 && userTenantMapper.lambda().eq(UserTenant::getTenantId, tenantId).count() >= limit) {
            throw new ServiceException("员工数量已达到当前套餐上限");
        }
    }

    private TenantEntitlement queryEntitlement(String tenantId) {
        return tenantEntitlementMapper.lambda()
            .eq(TenantEntitlement::getTenantId, tenantId)
            .one();
    }

    private List<MerchantStaffVo> queryStaffRows(String tenantId, MerchantStaffQueryBo bo) {
        List<UserTenant> bindings = userTenantMapper.lambda()
            .eq(UserTenant::getTenantId, tenantId)
            .eqIfPresent(UserTenant::getStoreId, bo.getStoreId())
            .eqIfText(UserTenant::getStaffRole, bo.getStaffRole())
            .eqIfText(UserTenant::getStatus, bo.getStatus())
            .list();
        if (bindings.isEmpty()) {
            return List.of();
        }
        Map<Long, SysUser> userMap = userMapper.selectBatchIds(bindings.stream().map(UserTenant::getUserId).toList())
            .stream().collect(Collectors.toMap(SysUser::getUserId, Function.identity()));
        Map<Long, Store> storeMap = storeMapper.selectBatchIds(bindings.stream().map(UserTenant::getStoreId).filter(Objects::nonNull).toList())
            .stream().collect(Collectors.toMap(Store::getStoreId, Function.identity()));
        String keyword = StringUtils.trimToEmpty(bo.getKeyword());
        return bindings.stream()
            .map(item -> buildStaffVo(item, userMap.get(item.getUserId()), storeMap.get(item.getStoreId())))
            .filter(item -> StringUtils.isBlank(keyword)
                || StringUtils.contains(item.getNickName(), keyword)
                || StringUtils.contains(item.getUserName(), keyword)
                || StringUtils.contains(item.getPhoneNumber(), keyword))
            .sorted(Comparator.comparing(MerchantStaffVo::getIsOwner).reversed().thenComparing(MerchantStaffVo::getUserId))
            .toList();
    }

    private MerchantStaffVo buildStaffVo(UserTenant binding, SysUser user, Store store) {
        MerchantStaffVo vo = new MerchantStaffVo();
        vo.setUserId(binding.getUserId());
        vo.setBindId(binding.getBindId());
        vo.setUserName(user == null ? "" : user.getUserName());
        vo.setNickName(user == null ? "" : user.getNickName());
        vo.setPhoneNumber(user == null ? "" : user.getPhoneNumber());
        vo.setStoreId(binding.getStoreId());
        vo.setStoreName(store == null ? "" : store.getStoreName());
        vo.setStaffRole(binding.getStaffRole());
        vo.setStaffRoleName(staffRoleName(binding.getStaffRole()));
        vo.setIsOwner(binding.getIsOwner());
        vo.setStatus(binding.getStatus());
        vo.setLastLoginTime(user == null ? null : user.getLoginDate());
        vo.setRemark(binding.getRemark());
        return vo;
    }

    private UserTenant requireStaffBinding(String tenantId, Long userId) {
        UserTenant binding = userTenantMapper.lambda()
            .eq(UserTenant::getTenantId, tenantId)
            .eq(UserTenant::getUserId, userId)
            .one();
        if (binding == null) {
            throw new ServiceException("员工不存在或不属于当前商户");
        }
        return binding;
    }

    private void validateStaffRole(String staffRole) {
        if (!STAFF_ROLES.contains(staffRole)) {
            throw new ServiceException("商户端只能新增店长、收银员、仓管或店员");
        }
    }

    private Long requireOwnerRoleId() {
        SysRole role = roleMapper.lambda()
            .eq(SysRole::getRoleKey, OWNER_ROLE_KEY)
            .eq(SysRole::getStatus, SYS_USER_NORMAL)
            .one();
        if (role == null) {
            throw new ServiceException("缺少西野序商户端角色 xiyo_owner，请先执行商户角色初始化SQL");
        }
        return role.getRoleId();
    }

    private String toSysUserStatus(String status) {
        return DISABLED.equals(status) ? SYS_USER_DISABLED : SYS_USER_NORMAL;
    }

    private String staffRoleName(String staffRole) {
        return switch (StringUtils.blankToDefault(staffRole, "")) {
            case "owner" -> "老板";
            case "manager" -> "店长";
            case "cashier" -> "收银员";
            case "warehouse" -> "仓管";
            case "clerk" -> "店员";
            default -> staffRole;
        };
    }

    private String generateStoreCode(String tenantId) {
        for (int i = 0; i < 5; i++) {
            String rawId = IdGeneratorUtil.nextId();
            String storeCode = "ST" + rawId.substring(Math.max(0, rawId.length() - 12));
            boolean exists = storeMapper.lambda()
                .eq(Store::getTenantId, tenantId)
                .eq(Store::getStoreCode, storeCode)
                .exists();
            if (!exists) {
                return storeCode;
            }
        }
        throw new ServiceException("门店编码生成失败，请重试");
    }

    private Integer sumTodayInboundQty(String tenantId, Collection<Long> storeIds) {
        List<InboundOrder> rows = inboundOrderMapper.lambda()
            .eq(InboundOrder::getTenantId, tenantId)
            .in(InboundOrder::getStoreId, storeIds)
            .ge(InboundOrder::getConfirmTime, LocalDate.now().atStartOfDay())
            .list();
        return rows.stream().map(InboundOrder::getTotalQty).filter(Objects::nonNull).reduce(0, Integer::sum);
    }

    private void fillStockStats(MerchantDashboardSummaryVo vo, String tenantId, Collection<Long> storeIds) {
        List<Stock> stocks = stockMapper.lambda()
            .eq(Stock::getTenantId, tenantId)
            .in(Stock::getStoreId, storeIds)
            .list();
        vo.setStockTotalQty(stocks.stream().map(Stock::getCurrentQty).filter(Objects::nonNull).reduce(0, Integer::sum));
        if (stocks.isEmpty()) {
            vo.setStockWarningCount(0);
            return;
        }
        Map<Long, GoodsSku> skuMap = goodsSkuMapper.selectBatchIds(stocks.stream().map(Stock::getSkuId).toList())
            .stream().collect(Collectors.toMap(GoodsSku::getSkuId, Function.identity(), (a, b) -> a));
        long warningCount = stocks.stream().filter(stock -> {
            GoodsSku sku = skuMap.get(stock.getSkuId());
            if (sku == null || sku.getWarnStock() == null) {
                return false;
            }
            return defaultInt(stock.getCurrentQty()) <= sku.getWarnStock();
        }).count();
        vo.setStockWarningCount(toInt(warningCount));
    }

    private Integer sumTodayLabelPrintQty(String tenantId, Collection<Long> storeIds) {
        List<LabelPrintTask> rows = labelPrintTaskMapper.lambda()
            .eq(LabelPrintTask::getTenantId, tenantId)
            .in(LabelPrintTask::getStoreId, storeIds)
            .ge(LabelPrintTask::getCreateTime, LocalDate.now().atStartOfDay())
            .list();
        return rows.stream().map(LabelPrintTask::getPrintedQty).filter(Objects::nonNull).reduce(0, Integer::sum);
    }

    private Integer queryAiRemainQuota(String tenantId) {
        TenantEntitlement entitlement = queryEntitlement(tenantId);
        if (entitlement == null) {
            return 0;
        }
        return Math.max(0, defaultInt(entitlement.getAiQuotaTotal()) - defaultInt(entitlement.getAiQuotaUsed()));
    }

    private <T> PageResult<T> page(List<T> rows, PageQuery pageQuery) {
        int pageNum = pageQuery.getPageNum() == null || pageQuery.getPageNum() <= 0 ? PageQuery.DEFAULT_PAGE_NUM : pageQuery.getPageNum();
        int pageSize = pageQuery.getPageSize() == null || pageQuery.getPageSize() <= 0 ? PageQuery.DEFAULT_PAGE_SIZE : pageQuery.getPageSize();
        int from = Math.min((pageNum - 1) * pageSize, rows.size());
        int to = Math.min(from + pageSize, rows.size());
        return PageResult.build(new ArrayList<>(rows.subList(from, to)), rows.size());
    }

    private int defaultInt(Integer value) {
        return value == null ? 0 : value;
    }

    private int toInt(long value) {
        return value > Integer.MAX_VALUE ? Integer.MAX_VALUE : (int) value;
    }

    private BigDecimal defaultAmount(BigDecimal amount) {
        return amount == null ? BigDecimal.ZERO : amount;
    }

    private String normalizeColorName(String colorName) {
        return StringUtils.blankToDefault(StringUtils.trimToNull(colorName), DEFAULT_COLOR_NAME);
    }

    private String normalizeSizeName(String sizeName) {
        return StringUtils.blankToDefault(StringUtils.trimToNull(sizeName), DEFAULT_SIZE_NAME);
    }

    private String buildSkuSpecKey(GoodsSku sku) {
        return buildSkuSpecKey(sku.getColorName(), sku.getSizeName());
    }

    private String buildSkuSpecKey(String colorName, String sizeName) {
        return normalizeColorName(colorName) + "##" + normalizeSizeName(sizeName);
    }

    private String generateBarcode(String tenantId) {
        for (int i = 0; i < 5; i++) {
            String id = IdGeneratorUtil.nextId();
            String suffix = id.length() > 10 ? id.substring(id.length() - 10) : id;
            String barcode = "XY" + NO_FORMATTER.format(LocalDateTime.now()) + suffix;
            long count = goodsSkuMapper.lambda()
                .eq(GoodsSku::getTenantId, tenantId)
                .eq(GoodsSku::getBarcode, barcode)
                .count();
            if (count == 0) {
                return barcode;
            }
        }
        throw new ServiceException("商品条码生成失败，请重试");
    }

    private String generateSkuCode(String tenantId) {
        for (int i = 0; i < 5; i++) {
            String id = IdGeneratorUtil.nextId();
            String suffix = id.length() > 10 ? id.substring(id.length() - 10) : id;
            String skuCode = "SKU" + NO_FORMATTER.format(LocalDateTime.now()) + suffix;
            long count = goodsSkuMapper.lambda()
                .eq(GoodsSku::getTenantId, tenantId)
                .eq(GoodsSku::getSkuCode, skuCode)
                .count();
            if (count == 0) {
                return skuCode;
            }
        }
        throw new ServiceException("SKU编码生成失败，请重试");
    }

    private record StoreScope(Long currentStoreId, String currentStoreName, List<Long> storeIds) {
    }

}
