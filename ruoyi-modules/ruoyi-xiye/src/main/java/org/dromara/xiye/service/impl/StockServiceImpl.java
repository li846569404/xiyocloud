package org.dromara.xiye.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.dromara.common.core.domain.PageResult;
import org.dromara.common.core.utils.MapstructUtils;
import org.dromara.common.mybatis.core.page.PageQuery;
import org.dromara.common.mybatis.core.query.QueryBuilder;
import org.dromara.xiye.domain.Stock;
import org.dromara.xiye.domain.bo.StockBo;
import org.dromara.xiye.domain.vo.StockVo;
import org.dromara.xiye.mapper.StockMapper;
import org.dromara.xiye.service.IStockService;
import org.springframework.stereotype.Service;

import java.util.Collection;
import java.util.List;

/**
 * 西野序库存Service业务层处理
 *
 * @author Xiyo
 * @date 2026-06-16
 */
@Slf4j
@RequiredArgsConstructor
@Service
public class StockServiceImpl implements IStockService {

    private final StockMapper stockMapper;

    @Override
    public StockVo queryById(Long stockId) {
        return stockMapper.selectVoById(stockId);
    }

    @Override
    public PageResult<StockVo> queryPageList(StockBo bo, PageQuery pageQuery) {
        LambdaQueryWrapper<Stock> lqw = buildQueryWrapper(bo);
        Page<StockVo> result = stockMapper.selectVoPage(pageQuery.build(), lqw);
        return PageResult.build(result.getRecords(), result.getTotal());
    }

    @Override
    public List<StockVo> queryList(StockBo bo) {
        LambdaQueryWrapper<Stock> lqw = buildQueryWrapper(bo);
        return stockMapper.selectVoList(lqw);
    }

    private LambdaQueryWrapper<Stock> buildQueryWrapper(StockBo bo) {
        return QueryBuilder.lambda(Stock.class)
            .eqIfText(Stock::getTenantId, bo.getTenantId())
            .eqIfPresent(Stock::getStoreId, bo.getStoreId())
            .eqIfPresent(Stock::getSkuId, bo.getSkuId())
            .eqIfPresent(Stock::getCurrentQty, bo.getCurrentQty())
            .eqIfPresent(Stock::getLockedQty, bo.getLockedQty())
            .eqIfPresent(Stock::getVersion, bo.getVersion())
            .orderByDesc(Stock::getCreateTime)
            .build();
    }

    @Override
    public Boolean insertByBo(StockBo bo) {
        Stock add = MapstructUtils.convert(bo, Stock.class);
        validEntityBeforeSave(add);
        boolean flag = stockMapper.insert(add) > 0;
        if (flag) {
            bo.setStockId(add.getStockId());
        }
        return flag;
    }

    @Override
    public Boolean updateByBo(StockBo bo) {
        Stock update = MapstructUtils.convert(bo, Stock.class);
        validEntityBeforeSave(update);
        return stockMapper.updateById(update) > 0;
    }

    private void validEntityBeforeSave(Stock entity) {
        // 可在此扩展通用业务校验
    }

    @Override
    public Boolean deleteWithValidByIds(Collection<Long> ids, Boolean isValid) {
        if (isValid) {
            // 可在此扩展删除前业务校验
        }
        return stockMapper.deleteByIds(ids) > 0;
    }

}
