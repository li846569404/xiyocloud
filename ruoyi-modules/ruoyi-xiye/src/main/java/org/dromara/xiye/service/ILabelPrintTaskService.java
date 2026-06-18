package org.dromara.xiye.service;

import org.dromara.common.core.domain.PageResult;
import org.dromara.common.mybatis.core.page.PageQuery;
import org.dromara.xiye.domain.bo.LabelPrintTaskBo;
import org.dromara.xiye.domain.vo.LabelPrintTaskVo;

import java.util.Collection;
import java.util.List;

/**
 * 西野序标签打印任务Service接口
 *
 * @author Xiyo
 * @date 2026-06-16
 */
public interface ILabelPrintTaskService {

    LabelPrintTaskVo queryById(Long taskId);

    PageResult<LabelPrintTaskVo> queryPageList(LabelPrintTaskBo bo, PageQuery pageQuery);

    List<LabelPrintTaskVo> queryList(LabelPrintTaskBo bo);

    Boolean insertByBo(LabelPrintTaskBo bo);

    Boolean updateByBo(LabelPrintTaskBo bo);

    Boolean updateStatus(Long taskId, String status);

    Boolean deleteWithValidByIds(Collection<Long> ids, Boolean isValid);

}
