package org.dromara.xiye.controller.platform;

import cn.dev33.satoken.annotation.SaCheckPermission;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import org.dromara.common.core.domain.PageResult;
import org.dromara.common.core.domain.R;
import org.dromara.common.log.annotation.Log;
import org.dromara.common.log.enums.BusinessType;
import org.dromara.common.mybatis.core.page.PageQuery;
import org.dromara.common.redis.annotation.RepeatSubmit;
import org.dromara.common.web.core.BaseController;
import org.dromara.xiye.domain.bo.PlatformStatusBo;
import org.dromara.xiye.domain.bo.PlatformStoreEditBo;
import org.dromara.xiye.domain.bo.PlatformStoreQueryBo;
import org.dromara.xiye.domain.vo.PlatformStoreVo;
import org.dromara.xiye.service.IXiyoPlatformStoreService;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 西野序平台门店管理
 *
 * @author Xiyo
 */
@Validated
@RequiredArgsConstructor
@RestController
@RequestMapping("/xiye/platform/store")
public class XiyoPlatformStoreController extends BaseController {

    private final IXiyoPlatformStoreService platformStoreService;

    @SaCheckPermission("xiye:platformStore:list")
    @GetMapping("/list")
    public R<PageResult<PlatformStoreVo>> list(PlatformStoreQueryBo bo, PageQuery pageQuery) {
        return R.ok(platformStoreService.queryPageList(bo, pageQuery));
    }

    @SaCheckPermission("xiye:platformStore:query")
    @GetMapping("/{storeId}")
    public R<PlatformStoreVo> getInfo(@NotNull(message = "主键不能为空") @PathVariable Long storeId) {
        return R.ok(platformStoreService.queryDetail(storeId));
    }

    @SaCheckPermission("xiye:platformStore:edit")
    @Log(title = "西野序平台门店", businessType = BusinessType.UPDATE)
    @RepeatSubmit()
    @PutMapping("/{storeId}")
    public R<Void> edit(@NotNull(message = "主键不能为空") @PathVariable Long storeId,
                        @Validated @RequestBody PlatformStoreEditBo bo) {
        return toAjax(platformStoreService.updateStore(storeId, bo));
    }

    @SaCheckPermission("xiye:platformStore:edit")
    @Log(title = "西野序平台门店状态", businessType = BusinessType.UPDATE)
    @RepeatSubmit()
    @PutMapping("/{storeId}/status")
    public R<Void> changeStatus(@NotNull(message = "主键不能为空") @PathVariable Long storeId,
                                @Validated @RequestBody PlatformStatusBo bo) {
        return toAjax(platformStoreService.updateStatus(storeId, bo.getStatus()));
    }
}
