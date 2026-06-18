package org.dromara.xiye.service;

import org.dromara.common.core.domain.PageResult;
import org.dromara.common.mybatis.core.page.PageQuery;
import org.dromara.xiye.domain.bo.AiRecognitionImageBo;
import org.dromara.xiye.domain.vo.AiRecognitionImageVo;

import java.util.Collection;
import java.util.List;

/**
 * 西野序AI识别图片Service接口
 *
 * @author Xiyo
 * @date 2026-06-16
 */
public interface IAiRecognitionImageService {

    AiRecognitionImageVo queryById(Long imageId);

    PageResult<AiRecognitionImageVo> queryPageList(AiRecognitionImageBo bo, PageQuery pageQuery);

    List<AiRecognitionImageVo> queryList(AiRecognitionImageBo bo);

    Boolean insertByBo(AiRecognitionImageBo bo);

    Boolean updateByBo(AiRecognitionImageBo bo);

    Boolean updateStatus(Long imageId, String status);

    Boolean deleteWithValidByIds(Collection<Long> ids, Boolean isValid);

}
