package org.dromara.xiye.domain.vo;

import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.util.List;

/**
 * 商户端当前用户上下文视图对象。
 *
 * @author Xiyo
 */
@Data
public class MerchantContextVo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    private String tenantId;

    private String merchantName;

    private Long currentStoreId;

    private String currentStoreName;

    private String staffRole;

    private String isOwner;

    private Boolean canAllStore;

    private List<StoreVo> stores;

}

