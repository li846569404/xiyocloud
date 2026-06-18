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
import org.dromara.xiye.domain.bo.LabelPrintTaskBo;
import org.dromara.xiye.domain.vo.LabelPrintTaskVo;
import org.dromara.xiye.service.ILabelPrintTaskService;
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
 * 西野序标签打印任务
 *
 * @author Xiyo
 * @date 2026-06-16
 */
@Validated
@RequiredArgsConstructor
@RestController
@RequestMapping("/xiye/labelPrintTask")
public class LabelPrintTaskController extends BaseController {

    private final ILabelPrintTaskService labelPrintTaskService;

    @SaCheckPermission("xiye:labelPrintTask:list")
    @GetMapping("/list")
    public R<PageResult<LabelPrintTaskVo>> list(LabelPrintTaskBo bo, PageQuery pageQuery) {
        return R.ok(labelPrintTaskService.queryPageList(bo, pageQuery));
    }

    @SaCheckPermission("xiye:labelPrintTask:export")
    @Log(title = "西野序标签打印任务", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(LabelPrintTaskBo bo, HttpServletResponse response) {
        List<LabelPrintTaskVo> list = labelPrintTaskService.queryList(bo);
        ExcelBuilder.of(list, LabelPrintTaskVo.class).sheetName("西野序标签打印任务").toResponse(response);
    }

    @SaCheckPermission("xiye:labelPrintTask:query")
    @GetMapping("/{taskId}")
    public R<LabelPrintTaskVo> getInfo(@NotNull(message = "主键不能为空") @PathVariable Long taskId) {
        return R.ok(labelPrintTaskService.queryById(taskId));
    }

    @SaCheckPermission("xiye:labelPrintTask:add")
    @Log(title = "西野序标签打印任务", businessType = BusinessType.INSERT)
    @RepeatSubmit()
    @PostMapping()
    public R<Void> add(@Validated(AddGroup.class) @RequestBody LabelPrintTaskBo bo) {
        return toAjax(labelPrintTaskService.insertByBo(bo));
    }

    @SaCheckPermission("xiye:labelPrintTask:edit")
    @Log(title = "西野序标签打印任务", businessType = BusinessType.UPDATE)
    @RepeatSubmit()
    @PutMapping()
    public R<Void> edit(@Validated(EditGroup.class) @RequestBody LabelPrintTaskBo bo) {
        return toAjax(labelPrintTaskService.updateByBo(bo));
    }

    @SaCheckPermission("xiye:labelPrintTask:edit")
    @Log(title = "西野序标签打印任务", businessType = BusinessType.UPDATE)
    @PutMapping("/changeStatus")
    public R<Void> changeStatus(@RequestBody LabelPrintTaskBo bo) {
        return toAjax(labelPrintTaskService.updateStatus(bo.getTaskId(), bo.getStatus()));
    }

    @SaCheckPermission("xiye:labelPrintTask:remove")
    @Log(title = "西野序标签打印任务", businessType = BusinessType.DELETE)
    @DeleteMapping("/{taskIds}")
    public R<Void> remove(@NotEmpty(message = "主键不能为空") @PathVariable Long[] taskIds) {
        return toAjax(labelPrintTaskService.deleteWithValidByIds(List.of(taskIds), true));
    }

}
