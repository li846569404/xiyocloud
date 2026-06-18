package org.dromara.xiye.domain.vo;

import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;

/**
 * 商户端工作台统计视图对象。
 *
 * @author Xiyo
 */
@Data
public class MerchantDashboardSummaryVo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    private Long currentStoreId;

    private String currentStoreName;

    private BigDecimal todaySaleAmount = BigDecimal.ZERO;

    private Integer todaySaleOrderCount = 0;

    private Integer todaySaleQty = 0;

    private Integer todayInboundQty = 0;

    private Integer skuCount = 0;

    private Integer stockTotalQty = 0;

    private Integer stockWarningCount = 0;

    private Integer aiTodayRecognizeCount = 0;

    private Integer aiRemainQuota = 0;

    private Integer todayLabelPrintCount = 0;

    private Integer pendingStockCheckCount = 0;

    private String printerStatus = "not_ready";

    /**
     * 统计来源标识，not_ready 表示对应业务表或真实设备能力尚未落地。
     */
    private Map<String, String> sources = new HashMap<>();

}

