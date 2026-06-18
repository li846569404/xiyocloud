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
import org.dromara.xiye.domain.bo.InboundOrderBo;
import org.dromara.xiye.domain.vo.InboundOrderVo;
import org.dromara.xiye.service.IInboundOrderService;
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
 * 西野序入库单
 *
 * @author Xiyo
 * @date 2026-06-16
 */
@Validated
@RequiredArgsConstructor
@RestController
@RequestMapping("/xiye/inboundOrder")
public class InboundOrderController extends BaseController {

    private final IInboundOrderService inboundOrderService;

    @SaCheckPermission("xiye:inboundOrder:list")
    @GetMapping("/list")
    public R<PageResult<InboundOrderVo>> list(InboundOrderBo bo, PageQuery pageQuery) {
        return R.ok(inboundOrderService.queryPageList(bo, pageQuery));
    }

    @SaCheckPermission("xiye:inboundOrder:export")
    @Log(title = "西野序入库单", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(InboundOrderBo bo, HttpServletResponse response) {
        List<InboundOrderVo> list = inboundOrderService.queryList(bo);
        ExcelBuilder.of(list, InboundOrderVo.class).sheetName("西野序入库单").toResponse(response);
    }

    @SaCheckPermission("xiye:inboundOrder:query")
    @GetMapping("/{inboundId}")
    public R<InboundOrderVo> getInfo(@NotNull(message = "主键不能为空") @PathVariable Long inboundId) {
        return R.ok(inboundOrderService.queryById(inboundId));
    }

    @SaCheckPermission("xiye:inboundOrder:add")
    @Log(title = "西野序入库单", businessType = BusinessType.INSERT)
    @RepeatSubmit()
    @PostMapping()
    public R<Void> add(@Validated(AddGroup.class) @RequestBody InboundOrderBo bo) {
        return toAjax(inboundOrderService.insertByBo(bo));
    }

    @SaCheckPermission("xiye:inboundOrder:edit")
    @Log(title = "西野序入库单", businessType = BusinessType.UPDATE)
    @RepeatSubmit()
    @PutMapping()
    public R<Void> edit(@Validated(EditGroup.class) @RequestBody InboundOrderBo bo) {
        return toAjax(inboundOrderService.updateByBo(bo));
    }

    @SaCheckPermission("xiye:inboundOrder:edit")
    @Log(title = "西野序入库单", businessType = BusinessType.UPDATE)
    @PutMapping("/changeStatus")
    public R<Void> changeStatus(@RequestBody InboundOrderBo bo) {
        return toAjax(inboundOrderService.updateStatus(bo.getInboundId(), bo.getStatus()));
    }

    @SaCheckPermission("xiye:inboundOrder:remove")
    @Log(title = "西野序入库单", businessType = BusinessType.DELETE)
    @DeleteMapping("/{inboundIds}")
    public R<Void> remove(@NotEmpty(message = "主键不能为空") @PathVariable Long[] inboundIds) {
        return toAjax(inboundOrderService.deleteWithValidByIds(List.of(inboundIds), true));
    }

}
