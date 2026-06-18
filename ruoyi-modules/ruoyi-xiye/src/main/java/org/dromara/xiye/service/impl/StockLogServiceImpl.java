package org.dromara.xiye.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.dromara.common.core.domain.PageResult;
import org.dromara.common.core.utils.MapstructUtils;
import org.dromara.common.mybatis.core.page.PageQuery;
import org.dromara.common.mybatis.core.query.QueryBuilder;
import org.dromara.xiye.domain.StockLog;
import org.dromara.xiye.domain.bo.StockLogBo;
import org.dromara.xiye.domain.vo.StockLogVo;
import org.dromara.xiye.mapper.StockLogMapper;
import org.dromara.xiye.service.IStockLogService;
import org.springframework.stereotype.Service;

import java.util.Collection;
import java.util.List;

/**
 * 西野序库存流水Service业务层处理
 *
 * @author Xiyo
 * @date 2026-06-16
 */
@Slf4j
@RequiredArgsConstructor
@Service
public class StockLogServiceImpl implements IStockLogService {

    private final StockLogMapper stockLogMapper;

    @Override
    public StockLogVo queryById(Long logId) {
        return stockLogMapper.selectVoById(logId);
    }

    @Override
    public PageResult<StockLogVo> queryPageList(StockLogBo bo, PageQuery pageQuery) {
        LambdaQueryWrapper<StockLog> lqw = buildQueryWrapper(bo);
        Page<StockLogVo> result = stockLogMapper.selectVoPage(pageQuery.build(), lqw);
        return PageResult.build(result.getRecords(), result.getTotal());
    }

    @Override
    public List<StockLogVo> queryList(StockLogBo bo) {
        LambdaQueryWrapper<StockLog> lqw = buildQueryWrapper(bo);
        return stockLogMapper.selectVoList(lqw);
    }

    private LambdaQueryWrapper<StockLog> buildQueryWrapper(StockLogBo bo) {
        return QueryBuilder.lambda(StockLog.class)
            .eqIfText(StockLog::getTenantId, bo.getTenantId())
            .eqIfPresent(StockLog::getStoreId, bo.getStoreId())
            .eqIfPresent(StockLog::getSkuId, bo.getSkuId())
            .eqIfText(StockLog::getFlowType, bo.getFlowType())
            .eqIfText(StockLog::getBizType, bo.getBizType())
            .eqIfPresent(StockLog::getBizId, bo.getBizId())
            .eqIfText(StockLog::getBizNo, bo.getBizNo())
            .eqIfPresent(StockLog::getBeforeQty, bo.getBeforeQty())
            .eqIfPresent(StockLog::getChangeQty, bo.getChangeQty())
            .eqIfPresent(StockLog::getAfterQty, bo.getAfterQty())
            .eqIfPresent(StockLog::getOperatorId, bo.getOperatorId())
            .likeIfText(StockLog::getRemark, bo.getRemark())
            .orderByDesc(StockLog::getCreateTime)
            .build();
    }

    @Override
    public Boolean insertByBo(StockLogBo bo) {
        StockLog add = MapstructUtils.convert(bo, StockLog.class);
        validEntityBeforeSave(add);
        boolean flag = stockLogMapper.insert(add) > 0;
        if (flag) {
            bo.setLogId(add.getLogId());
        }
        return flag;
    }

    @Override
    public Boolean updateByBo(StockLogBo bo) {
        StockLog update = MapstructUtils.convert(bo, StockLog.class);
        validEntityBeforeSave(update);
        return stockLogMapper.updateById(update) > 0;
    }

    private void validEntityBeforeSave(StockLog entity) {
        // 可在此扩展通用业务校验
    }

    @Override
    public Boolean deleteWithValidByIds(Collection<Long> ids, Boolean isValid) {
        if (isValid) {
            // 可在此扩展删除前业务校验
        }
        return stockLogMapper.deleteByIds(ids) > 0;
    }

}
