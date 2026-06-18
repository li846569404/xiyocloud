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
import org.dromara.xiye.domain.bo.PlatformAiQuotaAdjustBo;
import org.dromara.xiye.domain.bo.PlatformAiQuotaQueryBo;
import org.dromara.xiye.domain.bo.PlatformAiQuotaRecordQueryBo;
import org.dromara.xiye.domain.vo.AiQuotaRecordVo;
import org.dromara.xiye.domain.vo.PlatformAiQuotaVo;
import org.dromara.xiye.service.IXiyoPlatformAiQuotaService;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 西野序平台AI额度管理
 *
 * @author Xiyo
 */
@Validated
@RequiredArgsConstructor
@RestController
@RequestMapping("/xiye/platform/aiQuota")
public class XiyoPlatformAiQuotaController extends BaseController {

    private final IXiyoPlatformAiQuotaService platformAiQuotaService;

    @SaCheckPermission("xiye:platformAiQuota:list")
    @GetMapping("/list")
    public R<PageResult<PlatformAiQuotaVo>> list(PlatformAiQuotaQueryBo bo, PageQuery pageQuery) {
        return R.ok(platformAiQuotaService.queryPageList(bo, pageQuery));
    }

    @SaCheckPermission("xiye:platformAiQuota:query")
    @GetMapping("/{tenantId}")
    public R<PlatformAiQuotaVo> getInfo(@NotBlank(message = "租户ID不能为空") @PathVariable String tenantId) {
        return R.ok(platformAiQuotaService.queryDetail(tenantId));
    }

    @SaCheckPermission("xiye:platformAiQuota:edit")
    @Log(title = "西野序AI额度赠送", businessType = BusinessType.UPDATE)
    @RepeatSubmit()
    @PostMapping("/{tenantId}/grant")
    public R<Void> grant(@NotBlank(message = "租户ID不能为空") @PathVariable String tenantId,
                         @Validated @RequestBody PlatformAiQuotaAdjustBo bo) {
        return toAjax(platformAiQuotaService.grant(tenantId, bo));
    }

    @SaCheckPermission("xiye:platformAiQuota:edit")
    @Log(title = "西野序AI额度扣减", businessType = BusinessType.UPDATE)
    @RepeatSubmit()
    @PostMapping("/{tenantId}/deduct")
    public R<Void> deduct(@NotBlank(message = "租户ID不能为空") @PathVariable String tenantId,
                          @Validated @RequestBody PlatformAiQuotaAdjustBo bo) {
        return toAjax(platformAiQuotaService.deduct(tenantId, bo));
    }

    @SaCheckPermission("xiye:platformAiQuota:query")
    @GetMapping("/record/list")
    public R<PageResult<AiQuotaRecordVo>> recordList(PlatformAiQuotaRecordQueryBo bo, PageQuery pageQuery) {
        return R.ok(platformAiQuotaService.queryRecordPageList(bo, pageQuery));
    }
}
