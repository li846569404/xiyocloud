package org.dromara.xiye.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.dromara.common.core.domain.PageResult;
import org.dromara.common.core.utils.MapstructUtils;
import org.dromara.common.mybatis.core.page.PageQuery;
import org.dromara.common.mybatis.core.query.QueryBuilder;
import org.dromara.xiye.domain.GoodsSpu;
import org.dromara.xiye.domain.bo.GoodsSpuBo;
import org.dromara.xiye.domain.vo.GoodsSpuVo;
import org.dromara.xiye.mapper.GoodsSpuMapper;
import org.dromara.xiye.service.IGoodsSpuService;
import org.springframework.stereotype.Service;

import java.util.Collection;
import java.util.List;

/**
 * 西野序商品SPUService业务层处理
 *
 * @author Xiyo
 * @date 2026-06-16
 */
@Slf4j
@RequiredArgsConstructor
@Service
public class GoodsSpuServiceImpl implements IGoodsSpuService {

    private final GoodsSpuMapper goodsSpuMapper;

    /**
     * 查询西野序商品SPU
     *
     * @param spuId 主键
     * @return 西野序商品SPU
     */
    @Override
    public GoodsSpuVo queryById(Long spuId) {
        return goodsSpuMapper.selectVoById(spuId);
    }

    /**
     * 分页查询西野序商品SPU列表
     *
     * @param bo        查询条件
     * @param pageQuery 分页参数
     * @return 西野序商品SPU分页列表
     */
    @Override
    public PageResult<GoodsSpuVo> queryPageList(GoodsSpuBo bo, PageQuery pageQuery) {
        LambdaQueryWrapper<GoodsSpu> lqw = buildQueryWrapper(bo);
        Page<GoodsSpuVo> result = goodsSpuMapper.selectVoPage(pageQuery.build(), lqw);
        return PageResult.build(result.getRecords(), result.getTotal());
    }

    /**
     * 查询符合条件的西野序商品SPU列表
     *
     * @param bo 查询条件
     * @return 西野序商品SPU列表
     */
    @Override
    public List<GoodsSpuVo> queryList(GoodsSpuBo bo) {
        LambdaQueryWrapper<GoodsSpu> lqw = buildQueryWrapper(bo);
        return goodsSpuMapper.selectVoList(lqw);
    }

    private LambdaQueryWrapper<GoodsSpu> buildQueryWrapper(GoodsSpuBo bo) {
        return QueryBuilder.lambda(GoodsSpu.class)
            .eqIfText(GoodsSpu::getTenantId, bo.getTenantId())
            .eqIfPresent(GoodsSpu::getCategoryId, bo.getCategoryId())
            .likeIfText(GoodsSpu::getGoodsName, bo.getGoodsName())
            .eqIfText(GoodsSpu::getStyleNo, bo.getStyleNo())
            .likeIfText(GoodsSpu::getBrand, bo.getBrand())
            .eqIfText(GoodsSpu::getSeason, bo.getSeason())
            .eqIfText(GoodsSpu::getGoodsYear, bo.getGoodsYear())
            .eqIfText(GoodsSpu::getStatus, bo.getStatus())
            .orderByDesc(GoodsSpu::getCreateTime)
            .build();
    }

    /**
     * 新增西野序商品SPU
     *
     * @param bo 西野序商品SPU
     * @return 是否新增成功
     */
    @Override
    public Boolean insertByBo(GoodsSpuBo bo) {
        GoodsSpu add = MapstructUtils.convert(bo, GoodsSpu.class);
        validEntityBeforeSave(add);
        boolean flag = goodsSpuMapper.insert(add) > 0;
        if (flag) {
            bo.setSpuId(add.getSpuId());
        }
        return flag;
    }

    /**
     * 修改西野序商品SPU
     *
     * @param bo 西野序商品SPU
     * @return 是否修改成功
     */
    @Override
    public Boolean updateByBo(GoodsSpuBo bo) {
        GoodsSpu update = MapstructUtils.convert(bo, GoodsSpu.class);
        validEntityBeforeSave(update);
        return goodsSpuMapper.updateById(update) > 0;
    }

    /**
     * 修改西野序商品SPU状态
     *
     * @param spuId  主键
     * @param status 状态值
     * @return 是否修改成功
     */
    @Override
    public Boolean updateStatus(Long spuId, String status) {
        return goodsSpuMapper.lambda()
            .set(GoodsSpu::getStatus, status)
            .eq(GoodsSpu::getSpuId, spuId)
            .update();
    }

    /**
     * 保存前的数据校验
     */
    private void validEntityBeforeSave(GoodsSpu entity) {
        // 可在此扩展通用业务校验
    }

    /**
     * 校验并批量删除西野序商品SPU信息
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
        return goodsSpuMapper.deleteByIds(ids) > 0;
    }

}
