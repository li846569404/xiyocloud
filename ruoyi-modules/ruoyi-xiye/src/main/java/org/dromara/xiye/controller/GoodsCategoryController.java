package org.dromara.xiye.controller;

import cn.dev33.satoken.annotation.SaCheckPermission;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import org.dromara.common.core.domain.R;
import org.dromara.common.core.validate.AddGroup;
import org.dromara.common.core.validate.EditGroup;
import org.dromara.common.excel.utils.ExcelBuilder;
import org.dromara.common.log.annotation.Log;
import org.dromara.common.log.enums.BusinessType;
import org.dromara.common.redis.annotation.RepeatSubmit;
import org.dromara.common.web.core.BaseController;
import org.dromara.xiye.domain.bo.GoodsCategoryBo;
import org.dromara.xiye.domain.vo.GoodsCategoryVo;
import org.dromara.xiye.service.IGoodsCategoryService;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 西野序商品分类
 *
 * @author Xiyo
 * @date 2026-06-16
 */
@Validated
@RequiredArgsConstructor
@RestController
@RequestMapping("/xiye/goodsCategory")
public class GoodsCategoryController extends BaseController {

    private final IGoodsCategoryService goodsCategoryService;

    /**
     * 查询西野序商品分类列表
     */
    @SaCheckPermission("xiye:goodsCategory:list")
    @GetMapping("/list")
    public R<List<GoodsCategoryVo>> list(GoodsCategoryBo bo) {
        List<GoodsCategoryVo> list = goodsCategoryService.queryList(bo);
        return R.ok(list);
    }

    /**
     * 导出西野序商品分类列表
     */
    @SaCheckPermission("xiye:goodsCategory:export")
    @Log(title = "西野序商品分类", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(GoodsCategoryBo bo, HttpServletResponse response) {
        List<GoodsCategoryVo> list = goodsCategoryService.queryList(bo);
        ExcelBuilder.of(list, GoodsCategoryVo.class).sheetName("西野序商品分类").toResponse(response);
    }

    /**
     * 获取西野序商品分类详细信息
     *
     * @param categoryId 主键
     */
    @SaCheckPermission("xiye:goodsCategory:query")
    @GetMapping("/{categoryId}")
    public R<GoodsCategoryVo> getInfo(@NotNull(message = "主键不能为空")
                                      @PathVariable Long categoryId) {
        return R.ok(goodsCategoryService.queryById(categoryId));
    }

    /**
     * 新增西野序商品分类
     */
    @SaCheckPermission("xiye:goodsCategory:add")
    @Log(title = "西野序商品分类", businessType = BusinessType.INSERT)
    @RepeatSubmit()
    @PostMapping()
    public R<Void> add(@Validated(AddGroup.class) @RequestBody GoodsCategoryBo bo) {
        return toAjax(goodsCategoryService.insertByBo(bo));
    }

    /**
     * 修改西野序商品分类
     */
    @SaCheckPermission("xiye:goodsCategory:edit")
    @Log(title = "西野序商品分类", businessType = BusinessType.UPDATE)
    @RepeatSubmit()
    @PutMapping()
    public R<Void> edit(@Validated(EditGroup.class) @RequestBody GoodsCategoryBo bo) {
        return toAjax(goodsCategoryService.updateByBo(bo));
    }

    /**
     * 修改西野序商品分类状态
     */
    @SaCheckPermission("xiye:goodsCategory:edit")
    @Log(title = "西野序商品分类", businessType = BusinessType.UPDATE)
    @PutMapping("/changeStatus")
    public R<Void> changeStatus(@RequestBody GoodsCategoryBo bo) {
        return toAjax(goodsCategoryService.updateStatus(bo.getCategoryId(), bo.getStatus()));
    }

    /**
     * 调整西野序商品分类排序
     */
    @SaCheckPermission("xiye:goodsCategory:edit")
    @Log(title = "西野序商品分类", businessType = BusinessType.UPDATE)
    @PutMapping("/updateSort")
    public R<Void> updateSort(@RequestBody GoodsCategoryBo bo) {
        return toAjax(goodsCategoryService.updateSort(bo.getCategoryId(), bo.getOrderNum()));
    }

    /**
     * 删除西野序商品分类
     *
     * @param categoryIds 主键串
     */
    @SaCheckPermission("xiye:goodsCategory:remove")
    @Log(title = "西野序商品分类", businessType = BusinessType.DELETE)
    @DeleteMapping("/{categoryIds}")
    public R<Void> remove(@NotEmpty(message = "主键不能为空")
                          @PathVariable Long[] categoryIds) {
        return toAjax(goodsCategoryService.deleteWithValidByIds(List.of(categoryIds), true));
    }

}
