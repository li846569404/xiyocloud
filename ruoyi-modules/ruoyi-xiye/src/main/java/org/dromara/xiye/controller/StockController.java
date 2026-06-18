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
import org.dromara.xiye.domain.bo.StockBo;
import org.dromara.xiye.domain.vo.StockVo;
import org.dromara.xiye.service.IStockService;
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
 * 西野序库存
 *
 * @author Xiyo
 * @date 2026-06-16
 */
@Validated
@RequiredArgsConstructor
@RestController
@RequestMapping("/xiye/stock")
public class StockController extends BaseController {

    private final IStockService stockService;

    @SaCheckPermission("xiye:stock:list")
    @GetMapping("/list")
    public R<PageResult<StockVo>> list(StockBo bo, PageQuery pageQuery) {
        return R.ok(stockService.queryPageList(bo, pageQuery));
    }

    @SaCheckPermission("xiye:stock:export")
    @Log(title = "西野序库存", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(StockBo bo, HttpServletResponse response) {
        List<StockVo> list = stockService.queryList(bo);
        ExcelBuilder.of(list, StockVo.class).sheetName("西野序库存").toResponse(response);
    }

    @SaCheckPermission("xiye:stock:query")
    @GetMapping("/{stockId}")
    public R<StockVo> getInfo(@NotNull(message = "主键不能为空") @PathVariable Long stockId) {
        return R.ok(stockService.queryById(stockId));
    }

    @SaCheckPermission("xiye:stock:add")
    @Log(title = "西野序库存", businessType = BusinessType.INSERT)
    @RepeatSubmit()
    @PostMapping()
    public R<Void> add(@Validated(AddGroup.class) @RequestBody StockBo bo) {
        throw new ServiceException("库存必须通过库存领域服务变更");
    }

    @SaCheckPermission("xiye:stock:edit")
    @Log(title = "西野序库存", businessType = BusinessType.UPDATE)
    @RepeatSubmit()
    @PutMapping()
    public R<Void> edit(@Validated(EditGroup.class) @RequestBody StockBo bo) {
        throw new ServiceException("库存必须通过库存领域服务变更");
    }

    @SaCheckPermission("xiye:stock:remove")
    @Log(title = "西野序库存", businessType = BusinessType.DELETE)
    @DeleteMapping("/{stockIds}")
    public R<Void> remove(@NotEmpty(message = "主键不能为空") @PathVariable Long[] stockIds) {
        throw new ServiceException("库存必须通过库存领域服务变更");
    }

}
