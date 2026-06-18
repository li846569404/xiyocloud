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
import org.dromara.xiye.domain.bo.LabelTemplateBo;
import org.dromara.xiye.domain.vo.LabelTemplateVo;
import org.dromara.xiye.service.ILabelTemplateService;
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
 * 西野序标签模板
 *
 * @author Xiyo
 * @date 2026-06-16
 */
@Validated
@RequiredArgsConstructor
@RestController
@RequestMapping("/xiye/labelTemplate")
public class LabelTemplateController extends BaseController {

    private final ILabelTemplateService labelTemplateService;

    /**
     * 查询西野序标签模板列表
     */
    @SaCheckPermission("xiye:labelTemplate:list")
    @GetMapping("/list")
    public R<PageResult<LabelTemplateVo>> list(LabelTemplateBo bo, PageQuery pageQuery) {
        return R.ok(labelTemplateService.queryPageList(bo, pageQuery));
    }

    /**
     * 导出西野序标签模板列表
     */
    @SaCheckPermission("xiye:labelTemplate:export")
    @Log(title = "西野序标签模板", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(LabelTemplateBo bo, HttpServletResponse response) {
        List<LabelTemplateVo> list = labelTemplateService.queryList(bo);
        ExcelBuilder.of(list, LabelTemplateVo.class).sheetName("西野序标签模板").toResponse(response);
    }

    /**
     * 获取西野序标签模板详细信息
     *
     * @param templateId 主键
     */
    @SaCheckPermission("xiye:labelTemplate:query")
    @GetMapping("/{templateId}")
    public R<LabelTemplateVo> getInfo(@NotNull(message = "主键不能为空")
                                      @PathVariable Long templateId) {
        return R.ok(labelTemplateService.queryById(templateId));
    }

    /**
     * 新增西野序标签模板
     */
    @SaCheckPermission("xiye:labelTemplate:add")
    @Log(title = "西野序标签模板", businessType = BusinessType.INSERT)
    @RepeatSubmit()
    @PostMapping()
    public R<Void> add(@Validated(AddGroup.class) @RequestBody LabelTemplateBo bo) {
        return toAjax(labelTemplateService.insertByBo(bo));
    }

    /**
     * 修改西野序标签模板
     */
    @SaCheckPermission("xiye:labelTemplate:edit")
    @Log(title = "西野序标签模板", businessType = BusinessType.UPDATE)
    @RepeatSubmit()
    @PutMapping()
    public R<Void> edit(@Validated(EditGroup.class) @RequestBody LabelTemplateBo bo) {
        return toAjax(labelTemplateService.updateByBo(bo));
    }

    /**
     * 修改西野序标签模板状态
     */
    @SaCheckPermission("xiye:labelTemplate:edit")
    @Log(title = "西野序标签模板", businessType = BusinessType.UPDATE)
    @PutMapping("/changeStatus")
    public R<Void> changeStatus(@RequestBody LabelTemplateBo bo) {
        return toAjax(labelTemplateService.updateStatus(bo.getTemplateId(), bo.getStatus()));
    }

    /**
     * 删除西野序标签模板
     *
     * @param templateIds 主键串
     */
    @SaCheckPermission("xiye:labelTemplate:remove")
    @Log(title = "西野序标签模板", businessType = BusinessType.DELETE)
    @DeleteMapping("/{templateIds}")
    public R<Void> remove(@NotEmpty(message = "主键不能为空")
                          @PathVariable Long[] templateIds) {
        return toAjax(labelTemplateService.deleteWithValidByIds(List.of(templateIds), true));
    }

}
