package org.dromara.xiye.controller;

import cn.dev33.satoken.annotation.SaCheckPermission;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import org.dromara.common.core.domain.PageResult;
import org.dromara.common.core.domain.R;
import org.dromara.common.core.exception.ServiceException;
import org.dromara.common.core.validate.AddGroup;
import org.dromara.common.core.validate.EditGroup;
import org.dromara.common.excel.utils.ExcelBuilder;
import org.dromara.common.log.annotation.Log;
import org.dromara.common.log.enums.BusinessType;
import org.dromara.common.mybatis.core.page.PageQuery;
import org.dromara.common.redis.annotation.RepeatSubmit;
import org.dromara.common.web.core.BaseController;
import org.dromara.xiye.domain.bo.StockLogBo;
import org.dromara.xiye.domain.vo.StockLogVo;
import org.dromara.xiye.service.IStockLogService;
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
 * 西野序库存流水
 *
 * @author Xiyo
 * @date 2026-06-16
 */
@Validated
@RequiredArgsConstructor
@RestController
@RequestMapping("/xiye/stockLog")
public class StockLogController extends BaseController {

    private final IStockLogService stockLogService;

    @SaCheckPermission("xiye:stockLog:list")
    @GetMapping("/list")
    public R<PageResult<StockLogVo>> list(StockLogBo bo, PageQuery pageQuery) {
        return R.ok(stockLogService.queryPageList(bo, pageQuery));
    }

    @SaCheckPermission("xiye:stockLog:export")
    @Log(title = "西野序库存流水", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(StockLogBo bo, HttpServletResponse response) {
        List<StockLogVo> list = stockLogService.queryList(bo);
        ExcelBuilder.of(list, StockLogVo.class).sheetName("西野序库存流水").toResponse(response);
    }

    @SaCheckPermission("xiye:stockLog:query")
    @GetMapping("/{logId}")
    public R<StockLogVo> getInfo(@NotNull(message = "主键不能为空") @PathVariable Long logId) {
        return R.ok(stockLogService.queryById(logId));
    }

    @SaCheckPermission("xiye:stockLog:add")
    @Log(title = "西野序库存流水", businessType = BusinessType.INSERT)
    @RepeatSubmit()
    @PostMapping()
    public R<Void> add(@Validated(AddGroup.class) @RequestBody StockLogBo bo) {
        throw new ServiceException("库存流水由库存领域服务自动生成");
    }

    @SaCheckPermission("xiye:stockLog:edit")
    @Log(title = "西野序库存流水", businessType = BusinessType.UPDATE)
    @RepeatSubmit()
    @PutMapping()
    public R<Void> edit(@Validated(EditGroup.class) @RequestBody StockLogBo bo) {
        throw new ServiceException("库存流水由库存领域服务自动生成");
    }

    @SaCheckPermission("xiye:stockLog:remove")
    @Log(title = "西野序库存流水", businessType = BusinessType.DELETE)
    @DeleteMapping("/{logIds}")
    public R<Void> remove(@NotEmpty(message = "主键不能为空") @PathVariable Long[] logIds) {
        throw new ServiceException("库存流水由库存领域服务自动生成");
    }

}
