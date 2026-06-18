package org.dromara.xiye.domain.bo;

import lombok.Data;

import java.io.Serial;
import java.io.Serializable;

/**
 * 商户端门店查询对象。
 *
 * @author Xiyo
 */
@Data
public class MerchantStoreQueryBo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 门店名称
     */
    private String storeName;

    /**
     * 联系电话
     */
    private String contactPhone;

    /**
     * 门店状态
     */
    private String status;

}

