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
import org.dromara.xiye.domain.bo.AiRecognitionImageBo;
import org.dromara.xiye.domain.vo.AiRecognitionImageVo;
import org.dromara.xiye.service.IAiRecognitionImageService;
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
 * 西野序AI识别图片
 *
 * @author Xiyo
 * @date 2026-06-16
 */
@Validated
@RequiredArgsConstructor
@RestController
@RequestMapping("/xiye/aiRecognitionImage")
public class AiRecognitionImageController extends BaseController {

    private final IAiRecognitionImageService aiRecognitionImageService;

    @SaCheckPermission("xiye:aiRecognitionImage:list")
    @GetMapping("/list")
    public R<PageResult<AiRecognitionImageVo>> list(AiRecognitionImageBo bo, PageQuery pageQuery) {
        return R.ok(aiRecognitionImageService.queryPageList(bo, pageQuery));
    }

    @SaCheckPermission("xiye:aiRecognitionImage:export")
    @Log(title = "西野序AI识别图片", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(AiRecognitionImageBo bo, HttpServletResponse response) {
        List<AiRecognitionImageVo> list = aiRecognitionImageService.queryList(bo);
        ExcelBuilder.of(list, AiRecognitionImageVo.class).sheetName("西野序AI识别图片").toResponse(response);
    }

    @SaCheckPermission("xiye:aiRecognitionImage:query")
    @GetMapping("/{imageId}")
    public R<AiRecognitionImageVo> getInfo(@NotNull(message = "主键不能为空") @PathVariable Long imageId) {
        return R.ok(aiRecognitionImageService.queryById(imageId));
    }

    @SaCheckPermission("xiye:aiRecognitionImage:add")
    @Log(title = "西野序AI识别图片", businessType = BusinessType.INSERT)
    @RepeatSubmit()
    @PostMapping()
    public R<Void> add(@Validated(AddGroup.class) @RequestBody AiRecognitionImageBo bo) {
        return toAjax(aiRecognitionImageService.insertByBo(bo));
    }

    @SaCheckPermission("xiye:aiRecognitionImage:edit")
    @Log(title = "西野序AI识别图片", businessType = BusinessType.UPDATE)
    @RepeatSubmit()
    @PutMapping()
    public R<Void> edit(@Validated(EditGroup.class) @RequestBody AiRecognitionImageBo bo) {
        return toAjax(aiRecognitionImageService.updateByBo(bo));
    }

    @SaCheckPermission("xiye:aiRecognitionImage:edit")
    @Log(title = "西野序AI识别图片", businessType = BusinessType.UPDATE)
    @PutMapping("/changeStatus")
    public R<Void> changeStatus(@RequestBody AiRecognitionImageBo bo) {
        return toAjax(aiRecognitionImageService.updateStatus(bo.getImageId(), bo.getStatus()));
    }

    @SaCheckPermission("xiye:aiRecognitionImage:remove")
    @Log(title = "西野序AI识别图片", businessType = BusinessType.DELETE)
    @DeleteMapping("/{imageIds}")
    public R<Void> remove(@NotEmpty(message = "主键不能为空") @PathVariable Long[] imageIds) {
        return toAjax(aiRecognitionImageService.deleteWithValidByIds(List.of(imageIds), true));
    }

}
