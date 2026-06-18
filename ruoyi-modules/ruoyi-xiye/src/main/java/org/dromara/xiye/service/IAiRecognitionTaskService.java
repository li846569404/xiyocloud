package org.dromara.xiye.service;

import org.dromara.common.core.domain.PageResult;
import org.dromara.common.mybatis.core.page.PageQuery;
import org.dromara.xiye.domain.bo.AiRecognitionTaskBo;
import org.dromara.xiye.domain.vo.AiRecognitionTaskVo;

import java.util.Collection;
import java.util.List;

/**
 * 西野序AI识别任务Service接口
 *
 * @author Xiyo
 * @date 2026-06-16
 */
public interface IAiRecognitionTaskService {

    AiRecognitionTaskVo queryById(Long taskId);

    PageResult<AiRecognitionTaskVo> queryPageList(AiRecognitionTaskBo bo, PageQuery pageQuery);

    List<AiRecognitionTaskVo> queryList(AiRecognitionTaskBo bo);

    Boolean insertByBo(AiRecognitionTaskBo bo);

    Boolean updateByBo(AiRecognitionTaskBo bo);

    Boolean updateStatus(Long taskId, String status);

    Boolean deleteWithValidByIds(Collection<Long> ids, Boolean isValid);

}
