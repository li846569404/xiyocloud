package org.dromara.xiye.domain.bo;

import io.github.linpeilie.annotations.AutoMapper;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import org.dromara.common.core.validate.AddGroup;
import org.dromara.common.core.validate.EditGroup;
import org.dromara.xiye.domain.GoodsCategory;

import java.io.Serial;
import java.io.Serializable;

/**
 * 西野序商品分类业务对象 xiyo_goods_category
 *
 * @author Xiyo
 * @date 2026-06-16
 */
@Data
@AutoMapper(target = GoodsCategory.class, reverseConvertGenerate = false)
public class GoodsCategoryBo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 分类ID
     */
    @NotNull(message = "分类ID不能为空", groups = {EditGroup.class})
    private Long categoryId;

    /**
     * 租户ID/商户ID
     */
    @NotBlank(message = "租户ID/商户ID不能为空", groups = {AddGroup.class, EditGroup.class})
    private String tenantId;

    /**
     * 父分类ID
     */
    @NotNull(message = "父分类ID不能为空", groups = {AddGroup.class, EditGroup.class})
    private Long parentId;

    /**
     * 祖级列表
     */
    private String ancestors;

    /**
     * 分类名称
     */
    @NotBlank(message = "分类名称不能为空", groups = {AddGroup.class, EditGroup.class})
    private String categoryName;

    /**
     * 显示顺序
     */
    private Integer orderNum;

    /**
     * 状态（normal正常 disabled停用）
     */
    private String status;

    /**
     * 备注
     */
    private String remark;

}
