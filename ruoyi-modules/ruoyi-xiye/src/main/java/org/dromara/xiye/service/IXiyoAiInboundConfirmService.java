package org.dromara.xiye.service;

import org.dromara.xiye.domain.bo.AiInboundConfirmBo;
import org.dromara.xiye.domain.vo.AiInboundConfirmVo;

/**
 * 西野序 AI 确认入库服务。
 *
 * @author Xiyo
 */
public interface IXiyoAiInboundConfirmService {

    /**
     * 将待确认 AI 识别明细转为正式商品、SKU、入库单和库存。
     *
     * @param taskId AI识别任务ID
     * @param bo     确认入库请求
     * @return 入库确认结果
     */
    AiInboundConfirmVo confirmInbound(Long taskId, AiInboundConfirmBo bo);

}
