package org.dromara.xiye.service;

import org.dromara.common.core.domain.PageResult;
import org.dromara.common.mybatis.core.page.PageQuery;
import org.dromara.xiye.domain.bo.StockLogBo;
import org.dromara.xiye.domain.vo.StockLogVo;

import java.util.Collection;
import java.util.List;

/**
 * 西野序库存流水Service接口
 *
 * @author Xiyo
 * @date 2026-06-16
 */
public interface IStockLogService {

    StockLogVo queryById(Long logId);

    PageResult<StockLogVo> queryPageList(StockLogBo bo, PageQuery pageQuery);

    List<StockLogVo> queryList(StockLogBo bo);

    Boolean insertByBo(StockLogBo bo);

    Boolean updateByBo(StockLogBo bo);

    Boolean deleteWithValidByIds(Collection<Long> ids, Boolean isValid);

}
