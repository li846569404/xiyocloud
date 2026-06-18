package org.dromara.xiye.domain.bo;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

/**
 * 商户端商品 SKU 保存对象。
 *
 * @author Xiyo
 */
@Data
public class MerchantGoodsSkuSaveBo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Valid
    @NotEmpty(message = "SKU 列表不能为空")
    private List<MerchantGoodsSkuFormBo> skuList = new ArrayList<>();
}
