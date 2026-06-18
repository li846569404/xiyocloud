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
 * 西野序SaaS套餐对象 xiyo_package
 *
 * @author Xiyo
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("xiyo_package")
public class XiyoPackage extends BaseEntity {

    @Serial
    private static final long serialVersionUID = 1L;

    @TableId(value = "package_id")
    private Long packageId;

    private String packageCode;

    private String packageName;

    private String packageDesc;

    private BigDecimal price;

    private Integer durationDays;

    private Integer storeLimit;

    private Integer staffLimit;

    private Integer goodsLimit;

    private Integer aiQuota;

    private Integer labelPrintLimit;

    private Integer sortOrder;

    private String status;

    private String isDefaultTrial;

    private String featureConfig;

    private String remark;

    @TableLogic
    private String delFlag;

}
