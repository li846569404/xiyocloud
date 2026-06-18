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
import org.dromara.xiye.domain.bo.GoodsSpuBo;
import org.dromara.xiye.domain.vo.GoodsSpuVo;
import org.dromara.xiye.service.IGoodsSpuService;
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
 * 西野序商品SPU
 *
 * @author Xiyo
 * @date 2026-06-16
 */
@Validated
@RequiredArgsConstructor
@RestController
@RequestMapping("/xiye/goodsSpu")
public class GoodsSpuController extends BaseController {

    private final IGoodsSpuService goodsSpuService;

    /**
     * 查询西野序商品SPU列表
     */
    @SaCheckPermission("xiye:goodsSpu:list")
    @GetMapping("/list")
    public R<PageResult<GoodsSpuVo>> list(GoodsSpuBo bo, PageQuery pageQuery) {
        return R.ok(goodsSpuService.queryPageList(bo, pageQuery));
    }

    /**
     * 导出西野序商品SPU列表
     */
    @SaCheckPermission("xiye:goodsSpu:export")
    @Log(title = "西野序商品SPU", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(GoodsSpuBo bo, HttpServletResponse response) {
        List<GoodsSpuVo> list = goodsSpuService.queryList(bo);
        ExcelBuilder.of(list, GoodsSpuVo.class).sheetName("西野序商品SPU").toResponse(response);
    }

    /**
     * 获取西野序商品SPU详细信息
     *
     * @param spuId 主键
     */
    @SaCheckPermission("xiye:goodsSpu:query")
    @GetMapping("/{spuId}")
    public R<GoodsSpuVo> getInfo(@NotNull(message = "主键不能为空")
                                 @PathVariable Long spuId) {
        return R.ok(goodsSpuService.queryById(spuId));
    }

    /**
     * 新增西野序商品SPU
     */
    @SaCheckPermission("xiye:goodsSpu:add")
    @Log(title = "西野序商品SPU", businessType = BusinessType.INSERT)
    @RepeatSubmit()
    @PostMapping()
    public R<Void> add(@Validated(AddGroup.class) @RequestBody GoodsSpuBo bo) {
        return toAjax(goodsSpuService.insertByBo(bo));
    }

    /**
     * 修改西野序商品SPU
     */
    @SaCheckPermission("xiye:goodsSpu:edit")
    @Log(title = "西野序商品SPU", businessType = BusinessType.UPDATE)
    @RepeatSubmit()
    @PutMapping()
    public R<Void> edit(@Validated(EditGroup.class) @RequestBody GoodsSpuBo bo) {
        return toAjax(goodsSpuService.updateByBo(bo));
    }

    /**
     * 修改西野序商品SPU状态
     */
    @SaCheckPermission("xiye:goodsSpu:edit")
    @Log(title = "西野序商品SPU", businessType = BusinessType.UPDATE)
    @PutMapping("/changeStatus")
    public R<Void> changeStatus(@RequestBody GoodsSpuBo bo) {
        return toAjax(goodsSpuService.updateStatus(bo.getSpuId(), bo.getStatus()));
    }

    /**
     * 删除西野序商品SPU
     *
     * @param spuIds 主键串
     */
    @SaCheckPermission("xiye:goodsSpu:remove")
    @Log(title = "西野序商品SPU", businessType = BusinessType.DELETE)
    @DeleteMapping("/{spuIds}")
    public R<Void> remove(@NotEmpty(message = "主键不能为空")
                          @PathVariable Long[] spuIds) {
        return toAjax(goodsSpuService.deleteWithValidByIds(List.of(spuIds), true));
    }

}
