package org.dromara.xiye.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.dromara.common.core.domain.PageResult;
import org.dromara.common.core.utils.MapstructUtils;
import org.dromara.common.mybatis.core.page.PageQuery;
import org.dromara.common.mybatis.core.query.QueryBuilder;
import org.dromara.xiye.domain.InboundOrder;
import org.dromara.xiye.domain.bo.InboundOrderBo;
import org.dromara.xiye.domain.vo.InboundOrderVo;
import org.dromara.xiye.mapper.InboundOrderMapper;
import org.dromara.xiye.service.IInboundOrderService;
import org.springframework.stereotype.Service;

import java.util.Collection;
import java.util.List;

/**
 * 西野序入库单Service业务层处理
 *
 * @author Xiyo
 * @date 2026-06-16
 */
@Slf4j
@RequiredArgsConstructor
@Service
public class InboundOrderServiceImpl implements IInboundOrderService {

    private final InboundOrderMapper inboundOrderMapper;

    @Override
    public InboundOrderVo queryById(Long inboundId) {
        return inboundOrderMapper.selectVoById(inboundId);
    }

    @Override
    public PageResult<InboundOrderVo> queryPageList(InboundOrderBo bo, PageQuery pageQuery) {
        LambdaQueryWrapper<InboundOrder> lqw = buildQueryWrapper(bo);
        Page<InboundOrderVo> result = inboundOrderMapper.selectVoPage(pageQuery.build(), lqw);
        return PageResult.build(result.getRecords(), result.getTotal());
    }

    @Override
    public List<InboundOrderVo> queryList(InboundOrderBo bo) {
        LambdaQueryWrapper<InboundOrder> lqw = buildQueryWrapper(bo);
        return inboundOrderMapper.selectVoList(lqw);
    }

    private LambdaQueryWrapper<InboundOrder> buildQueryWrapper(InboundOrderBo bo) {
        return QueryBuilder.lambda(InboundOrder.class)
            .eqIfText(InboundOrder::getTenantId, bo.getTenantId())
            .eqIfPresent(InboundOrder::getStoreId, bo.getStoreId())
            .eqIfText(InboundOrder::getInboundNo, bo.getInboundNo())
            .eqIfText(InboundOrder::getSourceType, bo.getSourceType())
            .eqIfPresent(InboundOrder::getSourceTaskId, bo.getSourceTaskId())
            .eqIfText(InboundOrder::getStatus, bo.getStatus())
            .eqIfPresent(InboundOrder::getTotalQty, bo.getTotalQty())
            .eqIfPresent(InboundOrder::getTotalCostAmount, bo.getTotalCostAmount())
            .eqIfPresent(InboundOrder::getOperatorId, bo.getOperatorId())
            .eqIfPresent(InboundOrder::getConfirmTime, bo.getConfirmTime())
            .likeIfText(InboundOrder::getRemark, bo.getRemark())
            .orderByDesc(InboundOrder::getCreateTime)
            .build();
    }

    @Override
    public Boolean insertByBo(InboundOrderBo bo) {
        InboundOrder add = MapstructUtils.convert(bo, InboundOrder.class);
        validEntityBeforeSave(add);
        boolean flag = inboundOrderMapper.insert(add) > 0;
        if (flag) {
            bo.setInboundId(add.getInboundId());
        }
        return flag;
    }

    @Override
    public Boolean updateByBo(InboundOrderBo bo) {
        InboundOrder update = MapstructUtils.convert(bo, InboundOrder.class);
        validEntityBeforeSave(update);
        return inboundOrderMapper.updateById(update) > 0;
    }

    @Override
    public Boolean updateStatus(Long inboundId, String status) {
        return inboundOrderMapper.lambda()
            .set(InboundOrder::getStatus, status)
            .eq(InboundOrder::getInboundId, inboundId)
            .update();
    }

    private void validEntityBeforeSave(InboundOrder entity) {
        // 可在此扩展通用业务校验
    }

    @Override
    public Boolean deleteWithValidByIds(Collection<Long> ids, Boolean isValid) {
        if (isValid) {
            // 可在此扩展删除前业务校验
        }
        return inboundOrderMapper.deleteByIds(ids) > 0;
    }

}
