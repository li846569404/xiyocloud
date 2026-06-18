package org.dromara.xiye.ai.domain;

import lombok.Data;

import java.math.BigDecimal;
import java.util.Map;

/**
 * AI OCR 识别出的服装商品明细。
 *
 * @author Xiyo
 */
@Data
public class AiOcrItem {

    /**
     * 商品名称。
     */
    private String goodsName;

    /**
     * 款号/货号。
     */
    private String styleNo;

    /**
     * 颜色名称。
     */
    private String colorName;

    /**
     * 尺码名称。
     */
    private String sizeName;

    /**
     * 数量。
     */
    private Integer qty;

    /**
     * 成本价。
     */
    private BigDecimal costPrice;

    /**
     * 建议零售价。
     */
    private BigDecimal salePrice;

    /**
     * 吊牌价。
     */
    private BigDecimal tagPrice;

    /**
     * 整体置信度，范围 0 到 1。
     */
    private BigDecimal confidence;

    /**
     * 字段级置信度。
     */
    private Map<String, BigDecimal> confidenceJson;

    /**
     * 来源备注。
     */
    private String remark;

    /**
     * 识别提醒。
     */
    private String warningMessage;

}
