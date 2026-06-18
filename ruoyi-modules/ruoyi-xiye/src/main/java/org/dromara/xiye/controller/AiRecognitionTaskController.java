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
import org.dromara.xiye.domain.bo.AiInboundConfirmBo;
import org.dromara.xiye.domain.bo.AiRecognizeBo;
import org.dromara.xiye.domain.bo.AiRecognitionTaskBo;
import org.dromara.xiye.domain.vo.AiInboundConfirmVo;
import org.dromara.xiye.domain.vo.AiRecognizeVo;
import org.dromara.xiye.domain.vo.AiRecognitionTaskDetailVo;
import org.dromara.xiye.domain.vo.AiRecognitionTaskVo;
import org.dromara.xiye.service.IAiRecognitionTaskService;
import org.dromara.xiye.service.IXiyoAiInboundConfirmService;
import org.dromara.xiye.service.IXiyoAiOcrService;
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
 * 西野序AI识别任务
 *
 * @author Xiyo
 * @date 2026-06-16
 */
@Validated
@RequiredArgsConstructor
@RestController
@RequestMapping("/xiye/aiRecognitionTask")
public class AiRecognitionTaskController extends BaseController {

    private final IAiRecognitionTaskService aiRecognitionTaskService;
    private final IXiyoAiOcrService xiyoAiOcrService;
    private final IXiyoAiInboundConfirmService xiyoAiInboundConfirmService;

    @SaCheckPermission("xiye:aiRecognitionTask:list")
    @GetMapping("/list")
    public R<PageResult<AiRecognitionTaskVo>> list(AiRecognitionTaskBo bo, PageQuery pageQuery) {
        return R.ok(aiRecognitionTaskService.queryPageList(bo, pageQuery));
    }

    @SaCheckPermission("xiye:aiRecognitionTask:export")
    @Log(title = "西野序AI识别任务", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(AiRecognitionTaskBo bo, HttpServletResponse response) {
        List<AiRecognitionTaskVo> list = aiRecognitionTaskService.queryList(bo);
        ExcelBuilder.of(list, AiRecognitionTaskVo.class).sheetName("西野序AI识别任务").toResponse(response);
    }

    @SaCheckPermission("xiye:aiRecognitionTask:query")
    @GetMapping("/{taskId}")
    public R<AiRecognitionTaskDetailVo> getInfo(@NotNull(message = "主键不能为空") @PathVariable Long taskId) {
        return R.ok(xiyoAiOcrService.queryDetail(taskId));
    }

    @SaCheckPermission("xiye:aiRecognitionTask:add")
    @Log(title = "西野序AI识别任务", businessType = BusinessType.INSERT)
    @RepeatSubmit()
    @PostMapping("/recognize")
    public R<AiRecognizeVo> recognize(@Validated @RequestBody AiRecognizeBo bo) {
        return R.ok(xiyoAiOcrService.recognize(bo));
    }

    @SaCheckPermission("xiye:aiRecognitionTask:edit")
    @Log(title = "西野序AI确认入库", businessType = BusinessType.UPDATE, isSaveRequestData = false, isSaveResponseData = false)
    @RepeatSubmit()
    @PostMapping("/{taskId}/confirmInbound")
    public R<AiInboundConfirmVo> confirmInbound(@NotNull(message = "主键不能为空") @PathVariable Long taskId,
                                                @Validated @RequestBody AiInboundConfirmBo bo) {
        return R.ok(xiyoAiInboundConfirmService.confirmInbound(taskId, bo));
    }

    @SaCheckPermission("xiye:aiRecognitionTask:add")
    @Log(title = "西野序AI识别任务", businessType = BusinessType.INSERT)
    @RepeatSubmit()
    @PostMapping()
    public R<Void> add(@Validated(AddGroup.class) @RequestBody AiRecognitionTaskBo bo) {
        return toAjax(aiRecognitionTaskService.insertByBo(bo));
    }

    @SaCheckPermission("xiye:aiRecognitionTask:edit")
    @Log(title = "西野序AI识别任务", businessType = BusinessType.UPDATE)
    @RepeatSubmit()
    @PutMapping()
    public R<Void> edit(@Validated(EditGroup.class) @RequestBody AiRecognitionTaskBo bo) {
        return toAjax(aiRecognitionTaskService.updateByBo(bo));
    }

    @SaCheckPermission("xiye:aiRecognitionTask:edit")
    @Log(title = "西野序AI识别任务", businessType = BusinessType.UPDATE)
    @PutMapping("/changeStatus")
    public R<Void> changeStatus(@RequestBody AiRecognitionTaskBo bo) {
        return toAjax(aiRecognitionTaskService.updateStatus(bo.getTaskId(), bo.getStatus()));
    }

    @SaCheckPermission("xiye:aiRecognitionTask:remove")
    @Log(title = "西野序AI识别任务", businessType = BusinessType.DELETE)
    @DeleteMapping("/{taskIds}")
    public R<Void> remove(@NotEmpty(message = "主键不能为空") @PathVariable Long[] taskIds) {
        return toAjax(aiRecognitionTaskService.deleteWithValidByIds(List.of(taskIds), true));
    }

}
