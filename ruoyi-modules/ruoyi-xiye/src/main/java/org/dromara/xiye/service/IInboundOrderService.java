package org.dromara.xiye.service;

import org.dromara.common.core.domain.PageResult;
import org.dromara.common.mybatis.core.page.PageQuery;
import org.dromara.xiye.domain.bo.InboundOrderBo;
import org.dromara.xiye.domain.vo.InboundOrderVo;

import java.util.Collection;
import java.util.List;

/**
 * 西野序入库单Service接口
 *
 * @author Xiyo
 * @date 2026-06-16
 */
public interface IInboundOrderService {

    InboundOrderVo queryById(Long inboundId);

    PageResult<InboundOrderVo> queryPageList(InboundOrderBo bo, PageQuery pageQuery);

    List<InboundOrderVo> queryList(InboundOrderBo bo);

    Boolean insertByBo(InboundOrderBo bo);

    Boolean updateByBo(InboundOrderBo bo);

    Boolean updateStatus(Long inboundId, String status);

    Boolean deleteWithValidByIds(Collection<Long> ids, Boolean isValid);

}
