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
import org.dromara.xiye.domain.bo.LabelPrintItemBo;
import org.dromara.xiye.domain.vo.LabelPrintItemVo;
import org.dromara.xiye.service.ILabelPrintItemService;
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
 * 西野序标签打印明细
 *
 * @author Xiyo
 * @date 2026-06-16
 */
@Validated
@RequiredArgsConstructor
@RestController
@RequestMapping("/xiye/labelPrintItem")
public class LabelPrintItemController extends BaseController {

    private final ILabelPrintItemService labelPrintItemService;

    @SaCheckPermission("xiye:labelPrintItem:list")
    @GetMapping("/list")
    public R<PageResult<LabelPrintItemVo>> list(LabelPrintItemBo bo, PageQuery pageQuery) {
        return R.ok(labelPrintItemService.queryPageList(bo, pageQuery));
    }

    @SaCheckPermission("xiye:labelPrintItem:export")
    @Log(title = "西野序标签打印明细", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(LabelPrintItemBo bo, HttpServletResponse response) {
        List<LabelPrintItemVo> list = labelPrintItemService.queryList(bo);
        ExcelBuilder.of(list, LabelPrintItemVo.class).sheetName("西野序标签打印明细").toResponse(response);
    }

    @SaCheckPermission("xiye:labelPrintItem:query")
    @GetMapping("/{itemId}")
    public R<LabelPrintItemVo> getInfo(@NotNull(message = "主键不能为空") @PathVariable Long itemId) {
        return R.ok(labelPrintItemService.queryById(itemId));
    }

    @SaCheckPermission("xiye:labelPrintItem:add")
    @Log(title = "西野序标签打印明细", businessType = BusinessType.INSERT)
    @RepeatSubmit()
    @PostMapping()
    public R<Void> add(@Validated(AddGroup.class) @RequestBody LabelPrintItemBo bo) {
        return toAjax(labelPrintItemService.insertByBo(bo));
    }

    @SaCheckPermission("xiye:labelPrintItem:edit")
    @Log(title = "西野序标签打印明细", businessType = BusinessType.UPDATE)
    @RepeatSubmit()
    @PutMapping()
    public R<Void> edit(@Validated(EditGroup.class) @RequestBody LabelPrintItemBo bo) {
        return toAjax(labelPrintItemService.updateByBo(bo));
    }

    @SaCheckPermission("xiye:labelPrintItem:remove")
    @Log(title = "西野序标签打印明细", businessType = BusinessType.DELETE)
    @DeleteMapping("/{itemIds}")
    public R<Void> remove(@NotEmpty(message = "主键不能为空") @PathVariable Long[] itemIds) {
        return toAjax(labelPrintItemService.deleteWithValidByIds(List.of(itemIds), true));
    }

}
