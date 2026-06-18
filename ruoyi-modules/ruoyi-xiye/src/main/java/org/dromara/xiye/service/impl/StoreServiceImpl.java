package org.dromara.xiye.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.dromara.common.core.domain.PageResult;
import org.dromara.common.core.utils.MapstructUtils;
import org.dromara.common.mybatis.core.page.PageQuery;
import org.dromara.common.mybatis.core.query.QueryBuilder;
import org.dromara.xiye.domain.Store;
import org.dromara.xiye.domain.bo.StoreBo;
import org.dromara.xiye.domain.vo.StoreVo;
import org.dromara.xiye.mapper.StoreMapper;
import org.dromara.xiye.service.IStoreService;
import org.springframework.stereotype.Service;

import java.util.Collection;
import java.util.List;

/**
 * 西野序门店Service业务层处理
 *
 * @author Xiyo
 * @date 2026-06-16
 */
@Slf4j
@RequiredArgsConstructor
@Service
public class StoreServiceImpl implements IStoreService {

    private final StoreMapper storeMapper;

    /**
     * 查询西野序门店
     *
     * @param storeId 主键
     * @return 西野序门店
     */
    @Override
    public StoreVo queryById(Long storeId) {
        return storeMapper.selectVoById(storeId);
    }

    /**
     * 分页查询西野序门店列表
     *
     * @param bo        查询条件
     * @param pageQuery 分页参数
     * @return 西野序门店分页列表
     */
    @Override
    public PageResult<StoreVo> queryPageList(StoreBo bo, PageQuery pageQuery) {
        LambdaQueryWrapper<Store> lqw = buildQueryWrapper(bo);
        Page<StoreVo> result = storeMapper.selectVoPage(pageQuery.build(), lqw);
        return PageResult.build(result.getRecords(), result.getTotal());
    }

    /**
     * 查询符合条件的西野序门店列表
     *
     * @param bo 查询条件
     * @return 西野序门店列表
     */
    @Override
    public List<StoreVo> queryList(StoreBo bo) {
        LambdaQueryWrapper<Store> lqw = buildQueryWrapper(bo);
        return storeMapper.selectVoList(lqw);
    }

    private LambdaQueryWrapper<Store> buildQueryWrapper(StoreBo bo) {
        return QueryBuilder.lambda(Store.class)
            .eqIfText(Store::getTenantId, bo.getTenantId())
            .likeIfText(Store::getStoreName, bo.getStoreName())
            .eqIfText(Store::getStoreCode, bo.getStoreCode())
            .likeIfText(Store::getContactName, bo.getContactName())
            .eqIfText(Store::getContactPhone, bo.getContactPhone())
            .eqIfText(Store::getAddress, bo.getAddress())
            .eqIfText(Store::getIsDefault, bo.getIsDefault())
            .eqIfText(Store::getStatus, bo.getStatus())
            .orderByAsc(Store::getStoreId)
            .build();
    }

    /**
     * 新增西野序门店
     *
     * @param bo 西野序门店
     * @return 是否新增成功
     */
    @Override
    public Boolean insertByBo(StoreBo bo) {
        Store add = MapstructUtils.convert(bo, Store.class);
        validEntityBeforeSave(add);
        boolean flag = storeMapper.insert(add) > 0;
        if (flag) {
            bo.setStoreId(add.getStoreId());
        }
        return flag;
    }

    /**
     * 修改西野序门店
     *
     * @param bo 西野序门店
     * @return 是否修改成功
     */
    @Override
    public Boolean updateByBo(StoreBo bo) {
        Store update = MapstructUtils.convert(bo, Store.class);
        validEntityBeforeSave(update);
        return storeMapper.updateById(update) > 0;
    }

    /**
     * 修改西野序门店状态
     *
     * @param storeId 主键
     * @param status  状态值
     * @return 是否修改成功
     */
    @Override
    public Boolean updateStatus(Long storeId, String status) {
        return storeMapper.lambda()
            .set(Store::getStatus, status)
            .eq(Store::getStoreId, storeId)
            .update();
    }

    /**
     * 保存前的数据校验
     */
    private void validEntityBeforeSave(Store entity) {
        // 可在此扩展通用业务校验
    }

    /**
     * 校验并批量删除西野序门店信息
     *
     * @param ids     待删除的主键集合
     * @param isValid 是否进行有效性校验
     * @return 是否删除成功
     */
    @Override
    public Boolean deleteWithValidByIds(Collection<Long> ids, Boolean isValid) {
        if (isValid) {
            // 可在此扩展删除前业务校验
        }
        return storeMapper.deleteByIds(ids) > 0;
    }

}
