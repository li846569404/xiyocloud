package org.dromara.xiye.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import lombok.RequiredArgsConstructor;
import org.dromara.common.core.exception.ServiceException;
import org.dromara.common.core.utils.StringUtils;
import org.dromara.common.mybatis.core.query.QueryBuilder;
import org.dromara.xiye.domain.Stock;
import org.dromara.xiye.domain.StockLog;
import org.dromara.xiye.domain.bo.StockChangeCommand;
import org.dromara.xiye.domain.vo.StockAvailableVo;
import org.dromara.xiye.mapper.StockLogMapper;
import org.dromara.xiye.mapper.StockMapper;
import org.dromara.xiye.service.IXiyoStockDomainService;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 西野序库存领域服务实现
 *
 * @author Xiyo
 * @date 2026-06-16
 */
@RequiredArgsConstructor
@Service
public class XiyoStockDomainServiceImpl implements IXiyoStockDomainService {

    private static final String FLOW_TYPE_IN = "in";
    private static final String FLOW_TYPE_OUT = "out";
    private static final String FLOW_TYPE_ADJUST = "adjust";

    private final StockMapper stockMapper;
    private final StockLogMapper stockLogMapper;

    /**
     * 入库增加库存。
     *
     * @param command 库存变更命令
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void increaseStock(StockChangeCommand command) {
        validBaseCommand(command);
        validChangeQty(command.getChangeQty());

        Stock stock = queryStock(command.getTenantId(), command.getStoreId(), command.getSkuId());
        if (stock == null) {
            insertNewStock(command, command.getChangeQty());
            insertStockLog(command, FLOW_TYPE_IN, 0, command.getChangeQty(), command.getChangeQty());
            return;
        }

        int beforeQty = defaultQty(stock.getCurrentQty());
        int afterQty = beforeQty + command.getChangeQty();
        int rows = stockMapper.lambda()
            .setIncrBy(Stock::getCurrentQty, command.getChangeQty())
            .setIncrBy(Stock::getVersion, 1)
            .eq(Stock::getTenantId, command.getTenantId())
            .eq(Stock::getStoreId, command.getStoreId())
            .eq(Stock::getSkuId, command.getSkuId())
            .eq(Stock::getVersion, stock.getVersion())
            .updateCount();
        if (rows == 0) {
            throw new ServiceException("库存已被其他操作修改，请重试");
        }
        insertStockLog(command, FLOW_TYPE_IN, beforeQty, command.getChangeQty(), afterQty);
    }

    /**
     * 出库扣减库存。
     *
     * @param command 库存变更命令
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void decreaseStock(StockChangeCommand command) {
        validBaseCommand(command);
        validChangeQty(command.getChangeQty());

        Stock stock = queryStock(command.getTenantId(), command.getStoreId(), command.getSkuId());
        if (stock == null) {
            throw new ServiceException("库存记录不存在");
        }
        int beforeQty = defaultQty(stock.getCurrentQty());
        int lockedQty = defaultQty(stock.getLockedQty());
        int availableQty = beforeQty - lockedQty;
        if (availableQty < command.getChangeQty()) {
            throw new ServiceException("可用库存不足");
        }

        int afterQty = beforeQty - command.getChangeQty();
        int rows = stockMapper.lambda()
            .setDecrBy(Stock::getCurrentQty, command.getChangeQty())
            .setIncrBy(Stock::getVersion, 1)
            .eq(Stock::getTenantId, command.getTenantId())
            .eq(Stock::getStoreId, command.getStoreId())
            .eq(Stock::getSkuId, command.getSkuId())
            .eq(Stock::getVersion, stock.getVersion())
            .apply("current_qty - locked_qty >= {0}", command.getChangeQty())
            .updateCount();
        if (rows == 0) {
            throw new ServiceException("库存已被其他操作修改，请重试");
        }
        insertStockLog(command, FLOW_TYPE_OUT, beforeQty, -command.getChangeQty(), afterQty);
    }

    /**
     * 调整库存到目标数量。
     *
     * @param command 库存变更命令
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void adjustStock(StockChangeCommand command) {
        validBaseCommand(command);
        validTargetQty(command.getTargetQty());

        Stock stock = queryStock(command.getTenantId(), command.getStoreId(), command.getSkuId());
        if (stock == null) {
            insertNewStock(command, command.getTargetQty());
            if (command.getTargetQty() > 0) {
                insertStockLog(command, FLOW_TYPE_ADJUST, 0, command.getTargetQty(), command.getTargetQty());
            }
            return;
        }

        int beforeQty = defaultQty(stock.getCurrentQty());
        int changeQty = command.getTargetQty() - beforeQty;
        if (changeQty == 0) {
            return;
        }

        int rows = stockMapper.lambda()
            .set(Stock::getCurrentQty, command.getTargetQty())
            .setIncrBy(Stock::getVersion, 1)
            .eq(Stock::getTenantId, command.getTenantId())
            .eq(Stock::getStoreId, command.getStoreId())
            .eq(Stock::getSkuId, command.getSkuId())
            .eq(Stock::getVersion, stock.getVersion())
            .updateCount();
        if (rows == 0) {
            throw new ServiceException("库存已被其他操作修改，请重试");
        }
        insertStockLog(command, FLOW_TYPE_ADJUST, beforeQty, changeQty, command.getTargetQty());
    }

    /**
     * 查询SKU可用库存。
     *
     * @param tenantId 租户ID/商户ID
     * @param storeId  门店ID
     * @param skuId    SKU ID
     * @return 可用库存数量
     */
    @Override
    public Integer getAvailableQty(String tenantId, Long storeId, Long skuId) {
        validStockKey(tenantId, storeId, skuId);
        Stock stock = queryStock(tenantId, storeId, skuId);
        if (stock == null) {
            return 0;
        }
        return defaultQty(stock.getCurrentQty()) - defaultQty(stock.getLockedQty());
    }

    /**
     * 批量查询SKU可用库存。
     *
     * @param tenantId 租户ID/商户ID
     * @param storeId  门店ID
     * @param skuIds   SKU ID集合
     * @return SKU ID 到可用库存信息的映射
     */
    @Override
    public Map<Long, StockAvailableVo> listAvailableQty(String tenantId, Long storeId, Collection<Long> skuIds) {
        if (StringUtils.isBlank(tenantId)) {
            throw new ServiceException("租户ID/商户ID不能为空");
        }
        if (storeId == null) {
            throw new ServiceException("门店ID不能为空");
        }
        Map<Long, StockAvailableVo> result = new HashMap<>();
        if (skuIds == null || skuIds.isEmpty()) {
            return result;
        }
        skuIds.forEach(skuId -> {
            if (skuId != null) {
                result.put(skuId, buildAvailableVo(skuId, 0, 0));
            }
        });
        if (result.isEmpty()) {
            return result;
        }

        List<Stock> stockList = stockMapper.selectList(QueryBuilder.lambda(Stock.class)
            .eqIfText(Stock::getTenantId, tenantId)
            .eqIfPresent(Stock::getStoreId, storeId)
            .inIfNotEmpty(Stock::getSkuId, result.keySet())
            .build());
        stockList.forEach(stock -> result.put(stock.getSkuId(), buildAvailableVo(
            stock.getSkuId(),
            defaultQty(stock.getCurrentQty()),
            defaultQty(stock.getLockedQty())
        )));
        return result;
    }

    private Stock queryStock(String tenantId, Long storeId, Long skuId) {
        LambdaQueryWrapper<Stock> lqw = QueryBuilder.lambda(Stock.class)
            .eqIfText(Stock::getTenantId, tenantId)
            .eqIfPresent(Stock::getStoreId, storeId)
            .eqIfPresent(Stock::getSkuId, skuId)
            .build();
        return stockMapper.selectOne(lqw);
    }

    private void insertNewStock(StockChangeCommand command, Integer currentQty) {
        Stock stock = new Stock();
        stock.setTenantId(command.getTenantId());
        stock.setStoreId(command.getStoreId());
        stock.setSkuId(command.getSkuId());
        stock.setCurrentQty(currentQty);
        stock.setLockedQty(0);
        stock.setVersion(0);
        try {
            stockMapper.insert(stock);
        } catch (DuplicateKeyException e) {
            throw new ServiceException("库存已被其他操作修改，请重试");
        }
    }

    private void insertStockLog(StockChangeCommand command, String flowType, Integer beforeQty, Integer changeQty, Integer afterQty) {
        StockLog stockLog = new StockLog();
        stockLog.setTenantId(command.getTenantId());
        stockLog.setStoreId(command.getStoreId());
        stockLog.setSkuId(command.getSkuId());
        stockLog.setFlowType(flowType);
        stockLog.setBizType(command.getBizType());
        stockLog.setBizId(command.getBizId());
        stockLog.setBizNo(command.getBizNo());
        stockLog.setBeforeQty(beforeQty);
        stockLog.setChangeQty(changeQty);
        stockLog.setAfterQty(afterQty);
        stockLog.setOperatorId(command.getOperatorId());
        stockLog.setRemark(command.getRemark());
        stockLogMapper.insert(stockLog);
    }

    private StockAvailableVo buildAvailableVo(Long skuId, Integer currentQty, Integer lockedQty) {
        StockAvailableVo vo = new StockAvailableVo();
        vo.setSkuId(skuId);
        vo.setCurrentQty(currentQty);
        vo.setLockedQty(lockedQty);
        vo.setAvailableQty(currentQty - lockedQty);
        return vo;
    }

    private void validBaseCommand(StockChangeCommand command) {
        if (command == null) {
            throw new ServiceException("库存变更命令不能为空");
        }
        validStockKey(command.getTenantId(), command.getStoreId(), command.getSkuId());
        if (StringUtils.isBlank(command.getBizType())) {
            throw new ServiceException("业务类型不能为空");
        }
    }

    private void validStockKey(String tenantId, Long storeId, Long skuId) {
        if (StringUtils.isBlank(tenantId)) {
            throw new ServiceException("租户ID/商户ID不能为空");
        }
        if (storeId == null) {
            throw new ServiceException("门店ID不能为空");
        }
        if (skuId == null) {
            throw new ServiceException("SKU ID不能为空");
        }
    }

    private void validChangeQty(Integer changeQty) {
        if (changeQty == null || changeQty <= 0) {
            throw new ServiceException("库存变动数量必须大于0");
        }
    }

    private void validTargetQty(Integer targetQty) {
        if (targetQty == null || targetQty < 0) {
            throw new ServiceException("目标库存不能小于0");
        }
    }

    private int defaultQty(Integer qty) {
        return qty == null ? 0 : qty;
    }

}
