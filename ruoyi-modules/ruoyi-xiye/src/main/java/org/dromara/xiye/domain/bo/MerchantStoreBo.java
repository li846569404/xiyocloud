package org.dromara.xiye.domain.bo;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;

/**
 * 商户端门店保存对象。
 *
 * @author Xiyo
 */
@Data
public class MerchantStoreBo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 门店名称
     */
    @NotBlank(message = "门店名称不能为空")
    private String storeName;

    /**
     * 联系人
     */
    private String contactName;

    /**
     * 联系电话
     */
    private String contactPhone;

    /**
     * 门店地址
     */
    private String address;

    /**
     * 门店状态
     */
    private String status;

    /**
     * 备注
     */
    private String remark;

}

