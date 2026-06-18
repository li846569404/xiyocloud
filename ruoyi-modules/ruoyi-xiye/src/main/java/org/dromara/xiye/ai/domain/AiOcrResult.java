package org.dromara.xiye.ai.domain;

import lombok.Data;

import java.util.ArrayList;
import java.util.List;

/**
 * AI OCR 识别结构化结果。
 *
 * @author Xiyo
 */
@Data
public class AiOcrResult {

    /**
     * 识别出的商品明细。
     */
    private List<AiOcrItem> items = new ArrayList<>();

    /**
     * 模型原始文本摘要，便于排错。
     */
    private String rawText;

    /**
     * 识别过程提示。
     */
    private List<String> warnings = new ArrayList<>();

}
