package org.dromara.xiye.controller;

import cn.dev33.satoken.annotation.SaCheckPermission;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import org.dromara.common.core.domain.PageResult;
import org.dromara.common.core.domain.R;
import org.dromara.common.core.validate.AddGroup;
import org.dromara.common.core.validate.EditGroup;
import org.dromara.common.excel.utils.ExcelBuilder;
import org.dromara.common.log.annotation.Log;
import org.dromara.common.log.enums.BusinessType;
import org.dromara.common.mybatis.core.page.PageQuery;
import org.dromara.common.redis.annotation.RepeatSubmit;
import org.dromara.common.web.core.BaseController;
import org.dromara.xiye.domain.bo.GoodsSkuBo;
import org.dromara.xiye.domain.vo.GoodsSkuVo;
import org.dromara.xiye.service.IGoodsSkuService;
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
 * 西野序商品SKU
 *
 * @author Xiyo
 * @date 2026-06-16
 */
@Validated
@RequiredArgsConstructor
@RestController
@RequestMapping("/xiye/goodsSku")
public class GoodsSkuController extends BaseController {

    private final IGoodsSkuService goodsSkuService;

    /**
     * 查询西野序商品SKU列表
     */
    @SaCheckPermission("xiye:goodsSku:list")
    @GetMapping("/list")
    public R<PageResult<GoodsSkuVo>> list(GoodsSkuBo bo, PageQuery pageQuery) {
        return R.ok(goodsSkuService.queryPageList(bo, pageQuery));
    }

    /**
     * 导出西野序商品SKU列表
     */
    @SaCheckPermission("xiye:goodsSku:export")
    @Log(title = "西野序商品SKU", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(GoodsSkuBo bo, HttpServletResponse response) {
        List<GoodsSkuVo> list = goodsSkuService.queryList(bo);
        ExcelBuilder.of(list, GoodsSkuVo.class).sheetName("西野序商品SKU").toResponse(response);
    }

    /**
     * 获取西野序商品SKU详细信息
     *
     * @param skuId 主键
     */
    @SaCheckPermission("xiye:goodsSku:query")
    @GetMapping("/{skuId}")
    public R<GoodsSkuVo> getInfo(@NotNull(message = "主键不能为空")
                                 @PathVariable Long skuId) {
        return R.ok(goodsSkuService.queryById(skuId));
    }

    /**
     * 新增西野序商品SKU
     */
    @SaCheckPermission("xiye:goodsSku:add")
    @Log(title = "西野序商品SKU", businessType = BusinessType.INSERT)
    @RepeatSubmit()
    @PostMapping()
    public R<Void> add(@Validated(AddGroup.class) @RequestBody GoodsSkuBo bo) {
        return toAjax(goodsSkuService.insertByBo(bo));
    }

    /**
     * 修改西野序商品SKU
     */
    @SaCheckPermission("xiye:goodsSku:edit")
    @Log(title = "西野序商品SKU", businessType = BusinessType.UPDATE)
    @RepeatSubmit()
    @PutMapping()
    public R<Void> edit(@Validated(EditGroup.class) @RequestBody GoodsSkuBo bo) {
        return toAjax(goodsSkuService.updateByBo(bo));
    }

    /**
     * 修改西野序商品SKU状态
     */
    @SaCheckPermission("xiye:goodsSku:edit")
    @Log(title = "西野序商品SKU", businessType = BusinessType.UPDATE)
    @PutMapping("/changeStatus")
    public R<Void> changeStatus(@RequestBody GoodsSkuBo bo) {
        return toAjax(goodsSkuService.updateStatus(bo.getSkuId(), bo.getStatus()));
    }

    /**
     * 删除西野序商品SKU
     *
     * @param skuIds 主键串
     */
    @SaCheckPermission("xiye:goodsSku:remove")
    @Log(title = "西野序商品SKU", businessType = BusinessType.DELETE)
    @DeleteMapping("/{skuIds}")
    public R<Void> remove(@NotEmpty(message = "主键不能为空")
                          @PathVariable Long[] skuIds) {
        return toAjax(goodsSkuService.deleteWithValidByIds(List.of(skuIds), true));
    }

}
