package org.dromara.xiye.domain.vo;

import io.github.linpeilie.annotations.AutoMapper;
import lombok.Data;
import org.dromara.xiye.domain.XiyoPackage;

import java.io.Serial;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 西野序SaaS套餐视图对象 xiyo_package
 *
 * @author Xiyo
 */
@Data
@AutoMapper(target = XiyoPackage.class)
public class XiyoPackageVo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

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
    private LocalDateTime createTime;

}
