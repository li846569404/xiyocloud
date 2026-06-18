package org.dromara.xiye.domain.bo;

import lombok.Data;

import java.io.Serial;
import java.io.Serializable;

/**
 * 商户端工作台查询对象。
 *
 * @author Xiyo
 */
@Data
public class MerchantDashboardQueryBo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 当前门店ID
     */
    private Long storeId;

    /**
     * 是否查询全部门店
     */
    private Boolean allStore;

}

