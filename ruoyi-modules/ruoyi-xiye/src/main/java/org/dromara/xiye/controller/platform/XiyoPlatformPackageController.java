package org.dromara.xiye.controller.platform;

import cn.dev33.satoken.annotation.SaCheckPermission;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import org.dromara.common.core.domain.PageResult;
import org.dromara.common.core.domain.R;
import org.dromara.common.core.validate.AddGroup;
import org.dromara.common.core.validate.EditGroup;
import org.dromara.common.log.annotation.Log;
import org.dromara.common.log.enums.BusinessType;
import org.dromara.common.mybatis.core.page.PageQuery;
import org.dromara.common.redis.annotation.RepeatSubmit;
import org.dromara.common.web.core.BaseController;
import org.dromara.xiye.domain.bo.PlatformStatusBo;
import org.dromara.xiye.domain.bo.XiyoPackageBo;
import org.dromara.xiye.domain.vo.XiyoPackageVo;
import org.dromara.xiye.service.IXiyoPlatformPackageService;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 西野序平台套餐管理
 *
 * @author Xiyo
 */
@Validated
@RequiredArgsConstructor
@RestController
@RequestMapping("/xiye/platform/package")
public class XiyoPlatformPackageController extends BaseController {

    private final IXiyoPlatformPackageService platformPackageService;

    @SaCheckPermission("xiye:platformPackage:list")
    @GetMapping("/list")
    public R<PageResult<XiyoPackageVo>> list(XiyoPackageBo bo, PageQuery pageQuery) {
        return R.ok(platformPackageService.queryPageList(bo, pageQuery));
    }

    @SaCheckPermission("xiye:platformPackage:query")
    @GetMapping("/{packageId}")
    public R<XiyoPackageVo> getInfo(@NotNull(message = "主键不能为空") @PathVariable Long packageId) {
        return R.ok(platformPackageService.queryById(packageId));
    }

    @SaCheckPermission("xiye:platformPackage:add")
    @Log(title = "西野序平台套餐", businessType = BusinessType.INSERT)
    @RepeatSubmit()
    @PostMapping()
    public R<Void> add(@Validated(AddGroup.class) @RequestBody XiyoPackageBo bo) {
        return toAjax(platformPackageService.insertByBo(bo));
    }

    @SaCheckPermission("xiye:platformPackage:edit")
    @Log(title = "西野序平台套餐", businessType = BusinessType.UPDATE)
    @RepeatSubmit()
    @PutMapping("/{packageId}")
    public R<Void> edit(@NotNull(message = "主键不能为空") @PathVariable Long packageId,
                        @Validated(EditGroup.class) @RequestBody XiyoPackageBo bo) {
        return toAjax(platformPackageService.updateByBo(packageId, bo));
    }

    @SaCheckPermission("xiye:platformPackage:edit")
    @Log(title = "西野序平台套餐状态", businessType = BusinessType.UPDATE)
    @RepeatSubmit()
    @PutMapping("/{packageId}/status")
    public R<Void> changeStatus(@NotNull(message = "主键不能为空") @PathVariable Long packageId,
                                @Validated @RequestBody PlatformStatusBo bo) {
        return toAjax(platformPackageService.updateStatus(packageId, bo.getStatus()));
    }

    @SaCheckPermission("xiye:platformPackage:remove")
    @Log(title = "西野序平台套餐", businessType = BusinessType.DELETE)
    @DeleteMapping("/{packageId}")
    public R<Void> remove(@NotNull(message = "主键不能为空") @PathVariable Long packageId) {
        return toAjax(platformPackageService.deleteById(packageId));
    }
}
