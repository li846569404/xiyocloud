package org.dromara.xiye.controller.platform;

import cn.dev33.satoken.annotation.SaCheckPermission;
import jakarta.validation.constraints.NotBlank;
import lombok.RequiredArgsConstructor;
import org.dromara.common.core.domain.PageResult;
import org.dromara.common.core.domain.R;
import org.dromara.common.log.annotation.Log;
import org.dromara.common.log.enums.BusinessType;
import org.dromara.common.mybatis.core.page.PageQuery;
import org.dromara.common.redis.annotation.RepeatSubmit;
import org.dromara.common.web.core.BaseController;
import org.dromara.xiye.domain.bo.PlatformEntitlementEditBo;
import org.dromara.xiye.domain.bo.PlatformEntitlementQueryBo;
import org.dromara.xiye.domain.vo.PlatformEntitlementVo;
import org.dromara.xiye.service.IXiyoPlatformEntitlementService;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 西野序平台权益管理
 *
 * @author Xiyo
 */
@Validated
@RequiredArgsConstructor
@RestController
@RequestMapping("/xiye/platform/entitlement")
public class XiyoPlatformEntitlementController extends BaseController {

    private final IXiyoPlatformEntitlementService platformEntitlementService;

    @SaCheckPermission("xiye:platformEntitlement:list")
    @GetMapping("/list")
    public R<PageResult<PlatformEntitlementVo>> list(PlatformEntitlementQueryBo bo, PageQuery pageQuery) {
        return R.ok(platformEntitlementService.queryPageList(bo, pageQuery));
    }

    @SaCheckPermission("xiye:platformEntitlement:query")
    @GetMapping("/{tenantId}")
    public R<PlatformEntitlementVo> getInfo(@NotBlank(message = "租户ID不能为空") @PathVariable String tenantId) {
        return R.ok(platformEntitlementService.queryDetail(tenantId));
    }

    @SaCheckPermission("xiye:platformEntitlement:edit")
    @Log(title = "西野序平台权益调整", businessType = BusinessType.UPDATE)
    @RepeatSubmit()
    @PutMapping("/{tenantId}")
    public R<Void> edit(@NotBlank(message = "租户ID不能为空") @PathVariable String tenantId,
                        @Validated @RequestBody PlatformEntitlementEditBo bo) {
        return toAjax(platformEntitlementService.updateEntitlement(tenantId, bo));
    }
}
