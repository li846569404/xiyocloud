package org.dromara.xiye.service;

import org.dromara.xiye.domain.bo.AiRecognizeBo;
import org.dromara.xiye.domain.vo.AiRecognizeVo;
import org.dromara.xiye.domain.vo.AiRecognitionTaskDetailVo;

/**
 * 西野序 AI OCR 识别服务。
 *
 * @author Xiyo
 */
public interface IXiyoAiOcrService {

    /**
     * 创建 AI 识别任务并写入待确认明细。
     *
     * @param bo 识别请求
     * @return 识别任务响应
     */
    AiRecognizeVo recognize(AiRecognizeBo bo);

    /**
     * 查询 AI 识别任务详情。
     *
     * @param taskId 识别任务ID
     * @return 识别任务详情
     */
    AiRecognitionTaskDetailVo queryDetail(Long taskId);

}
