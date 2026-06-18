package org.dromara.xiye.service.impl;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.RequiredArgsConstructor;
import org.dromara.common.core.domain.PageResult;
import org.dromara.common.core.exception.ServiceException;
import org.dromara.common.core.utils.StringUtils;
import org.dromara.common.mybatis.core.page.PageQuery;
import org.dromara.xiye.domain.Store;
import org.dromara.xiye.domain.bo.PlatformStoreEditBo;
import org.dromara.xiye.domain.bo.PlatformStoreQueryBo;
import org.dromara.xiye.domain.vo.PlatformStoreVo;
import org.dromara.xiye.mapper.StoreMapper;
import org.dromara.xiye.service.IXiyoPlatformStoreService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Set;

/**
 * 平台门店管理Service业务层处理
 *
 * @author Xiyo
 */
@RequiredArgsConstructor
@Service
public class XiyoPlatformStoreServiceImpl implements IXiyoPlatformStoreService {

    private static final String YES = "Y";
    private static final Set<String> STORE_STATUS = Set.of("normal", "disabled");

    private final StoreMapper storeMapper;

    @Override
    public PageResult<PlatformStoreVo> queryPageList(PlatformStoreQueryBo bo, PageQuery pageQuery) {
        Page<PlatformStoreVo> result = storeMapper.selectPlatformStorePage(pageQuery.build(), bo);
        return PageResult.build(result.getRecords(), result.getTotal());
    }

    @Override
    public PlatformStoreVo queryDetail(Long storeId) {
        PlatformStoreVo detail = storeMapper.selectPlatformStoreDetail(storeId);
        if (detail == null) {
            throw new ServiceException("门店不存在或已删除");
        }
        return detail;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean updateStore(Long storeId, PlatformStoreEditBo bo) {
        validateStatus(bo.getStatus());
        requireStore(storeId);
        Store update = new Store();
        update.setStoreId(storeId);
        update.setStoreName(bo.getStoreName());
        update.setContactName(bo.getContactName());
        update.setContactPhone(bo.getContactPhone());
        update.setAddress(bo.getAddress());
        update.setStatus(StringUtils.blankToDefault(bo.getStatus(), "normal"));
        update.setRemark(bo.getRemark());
        return storeMapper.updateById(update) > 0;
    }

    @Override
    public Boolean updateStatus(Long storeId, String status) {
        validateStatus(status);
        Store store = requireStore(storeId);
        if ("disabled".equals(status) && YES.equals(store.getIsDefault())) {
            throw new ServiceException("默认门店不能直接停用");
        }
        return storeMapper.lambda()
            .set(Store::getStatus, status)
            .eq(Store::getStoreId, storeId)
            .update();
    }

    private Store requireStore(Long storeId) {
        Store store = storeMapper.selectById(storeId);
        if (store == null) {
            throw new ServiceException("门店不存在或已删除");
        }
        return store;
    }

    private void validateStatus(String status) {
        if (StringUtils.isNotBlank(status) && !STORE_STATUS.contains(status)) {
            throw new ServiceException("门店状态不正确");
        }
    }
}
