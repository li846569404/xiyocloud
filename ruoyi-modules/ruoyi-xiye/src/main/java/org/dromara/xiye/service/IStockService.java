package org.dromara.xiye.service;

import org.dromara.common.core.domain.PageResult;
import org.dromara.common.mybatis.core.page.PageQuery;
import org.dromara.xiye.domain.bo.StockBo;
import org.dromara.xiye.domain.vo.StockVo;

import java.util.Collection;
import java.util.List;

/**
 * 西野序库存Service接口
 *
 * @author Xiyo
 * @date 2026-06-16
 */
public interface IStockService {

    StockVo queryById(Long stockId);

    PageResult<StockVo> queryPageList(StockBo bo, PageQuery pageQuery);

    List<StockVo> queryList(StockBo bo);

    Boolean insertByBo(StockBo bo);

    Boolean updateByBo(StockBo bo);

    Boolean deleteWithValidByIds(Collection<Long> ids, Boolean isValid);

}
