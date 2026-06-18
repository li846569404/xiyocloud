package org.dromara.xiye.ai;

import org.dromara.xiye.ai.domain.AiOcrConfig;
import org.dromara.xiye.ai.domain.AiOcrResult;

import java.util.List;

/**
 * AI OCR 客户端。
 *
 * @author Xiyo
 */
public interface AiOcrClient {

    /**
     * 识别图片中的服装入库信息。
     *
     * @param config AI OCR运行时配置
     * @param imageUrls 图片 URL 列表
     * @return 结构化识别结果
     */
    AiOcrResult recognize(AiOcrConfig config, List<String> imageUrls);

}
