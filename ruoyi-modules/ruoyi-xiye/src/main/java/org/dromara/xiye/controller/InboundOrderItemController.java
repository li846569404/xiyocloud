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
import org.dromara.xiye.domain.bo.InboundOrderItemBo;
import org.dromara.xiye.domain.vo.InboundOrderItemVo;
import org.dromara.xiye.service.IInboundOrderItemService;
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
 * 西野序入库单明细
 *
 * @author Xiyo
 * @date 2026-06-16
 */
@Validated
@RequiredArgsConstructor
@RestController
@RequestMapping("/xiye/inboundOrderItem")
public class InboundOrderItemController extends BaseController {

    private final IInboundOrderItemService inboundOrderItemService;

    @SaCheckPermission("xiye:inboundOrderItem:list")
    @GetMapping("/list")
    public R<PageResult<InboundOrderItemVo>> list(InboundOrderItemBo bo, PageQuery pageQuery) {
        return R.ok(inboundOrderItemService.queryPageList(bo, pageQuery));
    }

    @SaCheckPermission("xiye:inboundOrderItem:export")
    @Log(title = "西野序入库单明细", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(InboundOrderItemBo bo, HttpServletResponse response) {
        List<InboundOrderItemVo> list = inboundOrderItemService.queryList(bo);
        ExcelBuilder.of(list, InboundOrderItemVo.class).sheetName("西野序入库单明细").toResponse(response);
    }

    @SaCheckPermission("xiye:inboundOrderItem:query")
    @GetMapping("/{itemId}")
    public R<InboundOrderItemVo> getInfo(@NotNull(message = "主键不能为空") @PathVariable Long itemId) {
        return R.ok(inboundOrderItemService.queryById(itemId));
    }

    @SaCheckPermission("xiye:inboundOrderItem:add")
    @Log(title = "西野序入库单明细", businessType = BusinessType.INSERT)
    @RepeatSubmit()
    @PostMapping()
    public R<Void> add(@Validated(AddGroup.class) @RequestBody InboundOrderItemBo bo) {
        return toAjax(inboundOrderItemService.insertByBo(bo));
    }

    @SaCheckPermission("xiye:inboundOrderItem:edit")
    @Log(title = "西野序入库单明细", businessType = BusinessType.UPDATE)
    @RepeatSubmit()
    @PutMapping()
    public R<Void> edit(@Validated(EditGroup.class) @RequestBody InboundOrderItemBo bo) {
        return toAjax(inboundOrderItemService.updateByBo(bo));
    }

    @SaCheckPermission("xiye:inboundOrderItem:remove")
    @Log(title = "西野序入库单明细", businessType = BusinessType.DELETE)
    @DeleteMapping("/{itemIds}")
    public R<Void> remove(@NotEmpty(message = "主键不能为空") @PathVariable Long[] itemIds) {
        return toAjax(inboundOrderItemService.deleteWithValidByIds(List.of(itemIds), true));
    }

}
