package org.dromara.xiye.domain;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.dromara.common.mybatis.core.domain.BaseEntity;

import java.io.Serial;
import java.math.BigDecimal;

/**
 * 西野序AI识别明细对象 xiyo_ai_recognition_item
 *
 * @author Xiyo
 * @date 2026-06-16
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("xiyo_ai_recognition_item")
public class AiRecognitionItem extends BaseEntity {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * AI识别明细ID
     */
    @TableId(value = "item_id")
    private Long itemId;

    /**
     * 租户ID/商户ID
     */
    private String tenantId;

    /**
     * AI识别任务ID
     */
    private Long taskId;

    /**
     * 来源图片ID
     */
    private Long imageId;

    /**
     * 商品名称
     */
    private String goodsName;

    /**
     * 款号/货号
     */
    private String styleNo;

    /**
     * 颜色名称
     */
    private String colorName;

    /**
     * 尺码名称
     */
    private String sizeName;

    /**
     * 数量
     */
    private Integer qty;

    /**
     * 成本价
     */
    private BigDecimal costPrice;

    /**
     * 零售价
     */
    private BigDecimal salePrice;

    /**
     * 吊牌价
     */
    private BigDecimal tagPrice;

    /**
     * 整体置信度
     */
    private BigDecimal confidence;

    /**
     * 字段置信度JSON字符串
     */
    private String confidenceJson;

    /**
     * 是否人工修改
     */
    private String manualEdited;

    /**
     * 确认状态
     */
    private String confirmStatus;

    /**
     * 备注
     */
    private String remark;

    /**
     * 删除标志（0代表存在 1代表删除）
     */
    @TableLogic
    private String delFlag;

}
