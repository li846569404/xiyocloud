package org.dromara.xiye.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.dromara.common.core.domain.PageResult;
import org.dromara.common.core.utils.MapstructUtils;
import org.dromara.common.mybatis.core.page.PageQuery;
import org.dromara.common.mybatis.core.query.QueryBuilder;
import org.dromara.xiye.domain.InboundOrderItem;
import org.dromara.xiye.domain.bo.InboundOrderItemBo;
import org.dromara.xiye.domain.vo.InboundOrderItemVo;
import org.dromara.xiye.mapper.InboundOrderItemMapper;
import org.dromara.xiye.service.IInboundOrderItemService;
import org.springframework.stereotype.Service;

import java.util.Collection;
import java.util.List;

/**
 * 西野序入库单明细Service业务层处理
 *
 * @author Xiyo
 * @date 2026-06-16
 */
@Slf4j
@RequiredArgsConstructor
@Service
public class InboundOrderItemServiceImpl implements IInboundOrderItemService {

    private final InboundOrderItemMapper inboundOrderItemMapper;

    @Override
    public InboundOrderItemVo queryById(Long itemId) {
        return inboundOrderItemMapper.selectVoById(itemId);
    }

    @Override
    public PageResult<InboundOrderItemVo> queryPageList(InboundOrderItemBo bo, PageQuery pageQuery) {
        LambdaQueryWrapper<InboundOrderItem> lqw = buildQueryWrapper(bo);
        Page<InboundOrderItemVo> result = inboundOrderItemMapper.selectVoPage(pageQuery.build(), lqw);
        return PageResult.build(result.getRecords(), result.getTotal());
    }

    @Override
    public List<InboundOrderItemVo> queryList(InboundOrderItemBo bo) {
        LambdaQueryWrapper<InboundOrderItem> lqw = buildQueryWrapper(bo);
        return inboundOrderItemMapper.selectVoList(lqw);
    }

    private LambdaQueryWrapper<InboundOrderItem> buildQueryWrapper(InboundOrderItemBo bo) {
        return QueryBuilder.lambda(InboundOrderItem.class)
            .eqIfText(InboundOrderItem::getTenantId, bo.getTenantId())
            .eqIfPresent(InboundOrderItem::getInboundId, bo.getInboundId())
            .eqIfPresent(InboundOrderItem::getSpuId, bo.getSpuId())
            .eqIfPresent(InboundOrderItem::getSkuId, bo.getSkuId())
            .eqIfText(InboundOrderItem::getBarcode, bo.getBarcode())
            .likeIfText(InboundOrderItem::getGoodsName, bo.getGoodsName())
            .eqIfText(InboundOrderItem::getColorName, bo.getColorName())
            .eqIfText(InboundOrderItem::getSizeName, bo.getSizeName())
            .eqIfPresent(InboundOrderItem::getQty, bo.getQty())
            .eqIfPresent(InboundOrderItem::getCostPrice, bo.getCostPrice())
            .eqIfPresent(InboundOrderItem::getSalePrice, bo.getSalePrice())
            .eqIfPresent(InboundOrderItem::getTagPrice, bo.getTagPrice())
            .orderByDesc(InboundOrderItem::getCreateTime)
            .build();
    }

    @Override
    public Boolean insertByBo(InboundOrderItemBo bo) {
        InboundOrderItem add = MapstructUtils.convert(bo, InboundOrderItem.class);
        validEntityBeforeSave(add);
        boolean flag = inboundOrderItemMapper.insert(add) > 0;
        if (flag) {
            bo.setItemId(add.getItemId());
        }
        return flag;
    }

    @Override
    public Boolean updateByBo(InboundOrderItemBo bo) {
        InboundOrderItem update = MapstructUtils.convert(bo, InboundOrderItem.class);
        validEntityBeforeSave(update);
        return inboundOrderItemMapper.updateById(update) > 0;
    }

    private void validEntityBeforeSave(InboundOrderItem entity) {
        // 可在此扩展通用业务校验
    }

    @Override
    public Boolean deleteWithValidByIds(Collection<Long> ids, Boolean isValid) {
        if (isValid) {
            // 可在此扩展删除前业务校验
        }
        return inboundOrderItemMapper.deleteByIds(ids) > 0;
    }

}
