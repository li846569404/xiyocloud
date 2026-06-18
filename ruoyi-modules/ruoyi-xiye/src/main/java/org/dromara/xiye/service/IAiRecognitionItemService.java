package org.dromara.xiye.service;

import org.dromara.common.core.domain.PageResult;
import org.dromara.common.mybatis.core.page.PageQuery;
import org.dromara.xiye.domain.bo.AiRecognitionItemBatchUpdateBo;
import org.dromara.xiye.domain.bo.AiRecognitionItemBo;
import org.dromara.xiye.domain.vo.AiRecognitionItemVo;

import java.util.Collection;
import java.util.List;

/**
 * 西野序AI识别明细Service接口
 *
 * @author Xiyo
 * @date 2026-06-16
 */
public interface IAiRecognitionItemService {

    AiRecognitionItemVo queryById(Long itemId);

    PageResult<AiRecognitionItemVo> queryPageList(AiRecognitionItemBo bo, PageQuery pageQuery);

    List<AiRecognitionItemVo> queryList(AiRecognitionItemBo bo);

    Boolean insertByBo(AiRecognitionItemBo bo);

    Boolean updateByBo(AiRecognitionItemBo bo);

    /**
     * 批量保存人工校对后的 AI 识别明细。
     *
     * @param bo 批量编辑对象
     * @return 保存后的识别明细
     */
    List<AiRecognitionItemVo> batchUpdateItems(AiRecognitionItemBatchUpdateBo bo);

    Boolean deleteWithValidByIds(Collection<Long> ids, Boolean isValid);

}
