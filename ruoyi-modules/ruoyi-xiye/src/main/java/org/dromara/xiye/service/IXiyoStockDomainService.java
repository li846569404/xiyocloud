package org.dromara.xiye.service;

import org.dromara.xiye.domain.bo.StockChangeCommand;
import org.dromara.xiye.domain.vo.StockAvailableVo;

import java.util.Collection;
import java.util.Map;

/**
 * 西野序库存领域服务接口
 *
 * @author Xiyo
 * @date 2026-06-16
 */
public interface IXiyoStockDomainService {

    /**
     * 入库增加库存。
     *
     * @param command 库存变更命令
     */
    void increaseStock(StockChangeCommand command);

    /**
     * 出库扣减库存。
     *
     * @param command 库存变更命令
     */
    void decreaseStock(StockChangeCommand command);

    /**
     * 调整库存到目标数量。
     *
     * @param command 库存变更命令
     */
    void adjustStock(StockChangeCommand command);

    /**
     * 查询SKU可用库存。
     *
     * @param tenantId 租户ID/商户ID
     * @param storeId  门店ID
     * @param skuId    SKU ID
     * @return 可用库存数量
     */
    Integer getAvailableQty(String tenantId, Long storeId, Long skuId);

    /**
     * 批量查询SKU可用库存。
     *
     * @param tenantId 租户ID/商户ID
     * @param storeId  门店ID
     * @param skuIds   SKU ID集合
     * @return SKU ID 到可用库存信息的映射
     */
    Map<Long, StockAvailableVo> listAvailableQty(String tenantId, Long storeId, Collection<Long> skuIds);

}
