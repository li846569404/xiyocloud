package org.dromara.xiye.service;

import org.dromara.common.core.domain.PageResult;
import org.dromara.common.mybatis.core.page.PageQuery;
import org.dromara.xiye.domain.bo.LabelPrintItemBo;
import org.dromara.xiye.domain.vo.LabelPrintItemVo;

import java.util.Collection;
import java.util.List;

/**
 * 西野序标签打印明细Service接口
 *
 * @author Xiyo
 * @date 2026-06-16
 */
public interface ILabelPrintItemService {

    LabelPrintItemVo queryById(Long itemId);

    PageResult<LabelPrintItemVo> queryPageList(LabelPrintItemBo bo, PageQuery pageQuery);

    List<LabelPrintItemVo> queryList(LabelPrintItemBo bo);

    Boolean insertByBo(LabelPrintItemBo bo);

    Boolean updateByBo(LabelPrintItemBo bo);

    Boolean deleteWithValidByIds(Collection<Long> ids, Boolean isValid);

}
