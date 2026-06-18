package org.dromara.xiye.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.dromara.common.core.domain.PageResult;
import org.dromara.common.core.utils.MapstructUtils;
import org.dromara.common.mybatis.core.page.PageQuery;
import org.dromara.common.mybatis.core.query.QueryBuilder;
import org.dromara.xiye.domain.GoodsSku;
import org.dromara.xiye.domain.bo.GoodsSkuBo;
import org.dromara.xiye.domain.vo.GoodsSkuVo;
import org.dromara.xiye.mapper.GoodsSkuMapper;
import org.dromara.xiye.service.IGoodsSkuService;
import org.springframework.stereotype.Service;

import java.util.Collection;
import java.util.List;

/**
 * 西野序商品SKUService业务层处理
 *
 * @author Xiyo
 * @date 2026-06-16
 */
@Slf4j
@RequiredArgsConstructor
@Service
public class GoodsSkuServiceImpl implements IGoodsSkuService {

    private final GoodsSkuMapper goodsSkuMapper;

    /**
     * 查询西野序商品SKU
     *
     * @param skuId 主键
     * @return 西野序商品SKU
     */
    @Override
    public GoodsSkuVo queryById(Long skuId) {
        return goodsSkuMapper.selectVoById(skuId);
    }

    /**
     * 分页查询西野序商品SKU列表
     *
     * @param bo        查询条件
     * @param pageQuery 分页参数
     * @return 西野序商品SKU分页列表
     */
    @Override
    public PageResult<GoodsSkuVo> queryPageList(GoodsSkuBo bo, PageQuery pageQuery) {
        LambdaQueryWrapper<GoodsSku> lqw = buildQueryWrapper(bo);
        Page<GoodsSkuVo> result = goodsSkuMapper.selectVoPage(pageQuery.build(), lqw);
        return PageResult.build(result.getRecords(), result.getTotal());
    }

    /**
     * 查询符合条件的西野序商品SKU列表
     *
     * @param bo 查询条件
     * @return 西野序商品SKU列表
     */
    @Override
    public List<GoodsSkuVo> queryList(GoodsSkuBo bo) {
        LambdaQueryWrapper<GoodsSku> lqw = buildQueryWrapper(bo);
        return goodsSkuMapper.selectVoList(lqw);
    }

    private LambdaQueryWrapper<GoodsSku> buildQueryWrapper(GoodsSkuBo bo) {
        return QueryBuilder.lambda(GoodsSku.class)
            .eqIfText(GoodsSku::getTenantId, bo.getTenantId())
            .eqIfPresent(GoodsSku::getSpuId, bo.getSpuId())
            .eqIfText(GoodsSku::getSkuCode, bo.getSkuCode())
            .eqIfText(GoodsSku::getBarcode, bo.getBarcode())
            .eqIfText(GoodsSku::getColorName, bo.getColorName())
            .eqIfText(GoodsSku::getSizeName, bo.getSizeName())
            .eqIfPresent(GoodsSku::getCostPrice, bo.getCostPrice())
            .eqIfPresent(GoodsSku::getSalePrice, bo.getSalePrice())
            .eqIfPresent(GoodsSku::getTagPrice, bo.getTagPrice())
            .eqIfPresent(GoodsSku::getWarnStock, bo.getWarnStock())
            .eqIfText(GoodsSku::getStatus, bo.getStatus())
            .orderByDesc(GoodsSku::getCreateTime)
            .build();
    }

    /**
     * 新增西野序商品SKU
     *
     * @param bo 西野序商品SKU
     * @return 是否新增成功
     */
    @Override
    public Boolean insertByBo(GoodsSkuBo bo) {
        GoodsSku add = MapstructUtils.convert(bo, GoodsSku.class);
        validEntityBeforeSave(add);
        boolean flag = goodsSkuMapper.insert(add) > 0;
        if (flag) {
            bo.setSkuId(add.getSkuId());
        }
        return flag;
    }

    /**
     * 修改西野序商品SKU
     *
     * @param bo 西野序商品SKU
     * @return 是否修改成功
     */
    @Override
    public Boolean updateByBo(GoodsSkuBo bo) {
        GoodsSku update = MapstructUtils.convert(bo, GoodsSku.class);
        validEntityBeforeSave(update);
        return goodsSkuMapper.updateById(update) > 0;
    }

    /**
     * 修改西野序商品SKU状态
     *
     * @param skuId  主键
     * @param status 状态值
     * @return 是否修改成功
     */
    @Override
    public Boolean updateStatus(Long skuId, String status) {
        return goodsSkuMapper.lambda()
            .set(GoodsSku::getStatus, status)
            .eq(GoodsSku::getSkuId, skuId)
            .update();
    }

    /**
     * 保存前的数据校验
     */
    private void validEntityBeforeSave(GoodsSku entity) {
        // 可在此扩展通用业务校验
    }

    /**
     * 校验并批量删除西野序商品SKU信息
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
        return goodsSkuMapper.deleteByIds(ids) > 0;
    }

}
