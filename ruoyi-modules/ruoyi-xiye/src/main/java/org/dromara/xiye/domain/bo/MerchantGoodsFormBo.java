package org.dromara.xiye.domain.bo;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;

/**
 * 商户端商品 SPU 表单对象。
 *
 * @author Xiyo
 */
@Data
public class MerchantGoodsFormBo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    private Long categoryId;

    @NotBlank(message = "商品名称不能为空")
    private String goodsName;

    @NotBlank(message = "款号不能为空")
    private String styleNo;

    private String brand;

    private String season;

    private String goodsYear;

    private Long mainImage;

    private String status;

    private String remark;

}
