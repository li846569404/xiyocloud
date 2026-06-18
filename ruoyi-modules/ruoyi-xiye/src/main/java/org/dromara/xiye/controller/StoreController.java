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
import org.dromara.xiye.domain.bo.StoreBo;
import org.dromara.xiye.domain.vo.StoreVo;
import org.dromara.xiye.service.IStoreService;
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
 * 西野序门店
 *
 * @author Xiyo
 * @date 2026-06-16
 */
@Validated
@RequiredArgsConstructor
@RestController
@RequestMapping("/xiye/store")
public class StoreController extends BaseController {

    private final IStoreService storeService;

    /**
     * 查询西野序门店列表
     */
    @SaCheckPermission("xiye:store:list")
    @GetMapping("/list")
    public R<PageResult<StoreVo>> list(StoreBo bo, PageQuery pageQuery) {
        return R.ok(storeService.queryPageList(bo, pageQuery));
    }

    /**
     * 导出西野序门店列表
     */
    @SaCheckPermission("xiye:store:export")
    @Log(title = "西野序门店", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(StoreBo bo, HttpServletResponse response) {
        List<StoreVo> list = storeService.queryList(bo);
        ExcelBuilder.of(list, StoreVo.class).sheetName("西野序门店").toResponse(response);
    }

    /**
     * 获取西野序门店详细信息
     *
     * @param storeId 主键
     */
    @SaCheckPermission("xiye:store:query")
    @GetMapping("/{storeId}")
    public R<StoreVo> getInfo(@NotNull(message = "主键不能为空")
                              @PathVariable Long storeId) {
        return R.ok(storeService.queryById(storeId));
    }

    /**
     * 新增西野序门店
     */
    @SaCheckPermission("xiye:store:add")
    @Log(title = "西野序门店", businessType = BusinessType.INSERT)
    @RepeatSubmit()
    @PostMapping()
    public R<Void> add(@Validated(AddGroup.class) @RequestBody StoreBo bo) {
        return toAjax(storeService.insertByBo(bo));
    }

    /**
     * 修改西野序门店
     */
    @SaCheckPermission("xiye:store:edit")
    @Log(title = "西野序门店", businessType = BusinessType.UPDATE)
    @RepeatSubmit()
    @PutMapping()
    public R<Void> edit(@Validated(EditGroup.class) @RequestBody StoreBo bo) {
        return toAjax(storeService.updateByBo(bo));
    }

    /**
     * 修改西野序门店状态
     */
    @SaCheckPermission("xiye:store:edit")
    @Log(title = "西野序门店", businessType = BusinessType.UPDATE)
    @PutMapping("/changeStatus")
    public R<Void> changeStatus(@RequestBody StoreBo bo) {
        return toAjax(storeService.updateStatus(bo.getStoreId(), bo.getStatus()));
    }

    /**
     * 删除西野序门店
     *
     * @param storeIds 主键串
     */
    @SaCheckPermission("xiye:store:remove")
    @Log(title = "西野序门店", businessType = BusinessType.DELETE)
    @DeleteMapping("/{storeIds}")
    public R<Void> remove(@NotEmpty(message = "主键不能为空")
                          @PathVariable Long[] storeIds) {
        return toAjax(storeService.deleteWithValidByIds(List.of(storeIds), true));
    }

}
