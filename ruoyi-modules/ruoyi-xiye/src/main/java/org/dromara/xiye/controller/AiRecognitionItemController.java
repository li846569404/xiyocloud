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
import org.dromara.xiye.domain.bo.AiRecognitionItemBatchUpdateBo;
import org.dromara.xiye.domain.bo.AiRecognitionItemBo;
import org.dromara.xiye.domain.vo.AiRecognitionItemVo;
import org.dromara.xiye.service.IAiRecognitionItemService;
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
 * 西野序AI识别明细
 *
 * @author Xiyo
 * @date 2026-06-16
 */
@Validated
@RequiredArgsConstructor
@RestController
@RequestMapping("/xiye/aiRecognitionItem")
public class AiRecognitionItemController extends BaseController {

    private final IAiRecognitionItemService aiRecognitionItemService;

    @SaCheckPermission("xiye:aiRecognitionItem:list")
    @GetMapping("/list")
    public R<PageResult<AiRecognitionItemVo>> list(AiRecognitionItemBo bo, PageQuery pageQuery) {
        return R.ok(aiRecognitionItemService.queryPageList(bo, pageQuery));
    }

    @SaCheckPermission("xiye:aiRecognitionItem:export")
    @Log(title = "西野序AI识别明细", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(AiRecognitionItemBo bo, HttpServletResponse response) {
        List<AiRecognitionItemVo> list = aiRecognitionItemService.queryList(bo);
        ExcelBuilder.of(list, AiRecognitionItemVo.class).sheetName("西野序AI识别明细").toResponse(response);
    }

    @SaCheckPermission("xiye:aiRecognitionItem:query")
    @GetMapping("/{itemId}")
    public R<AiRecognitionItemVo> getInfo(@NotNull(message = "主键不能为空") @PathVariable Long itemId) {
        return R.ok(aiRecognitionItemService.queryById(itemId));
    }

    @SaCheckPermission("xiye:aiRecognitionItem:add")
    @Log(title = "西野序AI识别明细", businessType = BusinessType.INSERT)
    @RepeatSubmit()
    @PostMapping()
    public R<Void> add(@Validated(AddGroup.class) @RequestBody AiRecognitionItemBo bo) {
        return toAjax(aiRecognitionItemService.insertByBo(bo));
    }

    @SaCheckPermission("xiye:aiRecognitionItem:edit")
    @Log(title = "西野序AI识别明细", businessType = BusinessType.UPDATE)
    @RepeatSubmit()
    @PutMapping()
    public R<Void> edit(@Validated(EditGroup.class) @RequestBody AiRecognitionItemBo bo) {
        return toAjax(aiRecognitionItemService.updateByBo(bo));
    }

    /**
     * 批量保存人工校对后的 AI 识别明细。
     *
     * @param bo 批量编辑对象
     * @return 保存后的识别明细
     */
    @SaCheckPermission("xiye:aiRecognitionItem:edit")
    @Log(title = "西野序AI识别明细人工校对", businessType = BusinessType.UPDATE)
    @RepeatSubmit()
    @PutMapping("/batchUpdate")
    public R<List<AiRecognitionItemVo>> batchUpdate(@Validated @RequestBody AiRecognitionItemBatchUpdateBo bo) {
        return R.ok(aiRecognitionItemService.batchUpdateItems(bo));
    }

    @SaCheckPermission("xiye:aiRecognitionItem:remove")
    @Log(title = "西野序AI识别明细", businessType = BusinessType.DELETE)
    @DeleteMapping("/{itemIds}")
    public R<Void> remove(@NotEmpty(message = "主键不能为空") @PathVariable Long[] itemIds) {
        return toAjax(aiRecognitionItemService.deleteWithValidByIds(List.of(itemIds), true));
    }

}
