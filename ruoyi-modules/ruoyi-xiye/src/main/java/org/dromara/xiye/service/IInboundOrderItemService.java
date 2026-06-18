package org.dromara.xiye.service;

import org.dromara.common.core.domain.PageResult;
import org.dromara.common.mybatis.core.page.PageQuery;
import org.dromara.xiye.domain.bo.InboundOrderItemBo;
import org.dromara.xiye.domain.vo.InboundOrderItemVo;

import java.util.Collection;
import java.util.List;

/**
 * 西野序入库单明细Service接口
 *
 * @author Xiyo
 * @date 2026-06-16
 */
public interface IInboundOrderItemService {

    InboundOrderItemVo queryById(Long itemId);

    PageResult<InboundOrderItemVo> queryPageList(InboundOrderItemBo bo, PageQuery pageQuery);

    List<InboundOrderItemVo> queryList(InboundOrderItemBo bo);

    Boolean insertByBo(InboundOrderItemBo bo);

    Boolean updateByBo(InboundOrderItemBo bo);

    Boolean deleteWithValidByIds(Collection<Long> ids, Boolean isValid);

}
