package org.dromara.xiye.controller.merchant;

import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import org.dromara.common.core.domain.PageResult;
import org.dromara.common.core.domain.R;
import org.dromara.common.log.annotation.Log;
import org.dromara.common.log.enums.BusinessType;
import org.dromara.common.mybatis.core.page.PageQuery;
import org.dromara.common.redis.annotation.RepeatSubmit;
import org.dromara.common.web.core.BaseController;
import org.dromara.xiye.domain.bo.MerchantStaffBo;
import org.dromara.xiye.domain.bo.MerchantStaffQueryBo;
import org.dromara.xiye.domain.bo.MerchantStaffResetPasswordBo;
import org.dromara.xiye.domain.bo.MerchantStaffStatusBo;
import org.dromara.xiye.domain.vo.MerchantStaffVo;
import org.dromara.xiye.service.IXiyoMerchantService;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 西野序商户端员工管理。
 *
 * @author Xiyo
 */
@Validated
@RequiredArgsConstructor
@RestController
@RequestMapping("/xiye/merchant/staff")
public class XiyoMerchantStaffController extends BaseController {

    private final IXiyoMerchantService xiyoMerchantService;

    @GetMapping("/list")
    public R<PageResult<MerchantStaffVo>> list(MerchantStaffQueryBo bo, PageQuery pageQuery) {
        return R.ok(xiyoMerchantService.queryStaffPage(bo, pageQuery));
    }

    @GetMapping("/{userId}")
    public R<MerchantStaffVo> getInfo(@NotNull(message = "用户ID不能为空") @PathVariable Long userId) {
        return R.ok(xiyoMerchantService.queryStaff(userId));
    }

    @Log(title = "商户端新增员工", businessType = BusinessType.INSERT)
    @RepeatSubmit
    @PostMapping
    public R<Void> add(@Validated @RequestBody MerchantStaffBo bo) {
        return toAjax(xiyoMerchantService.addStaff(bo));
    }

    @Log(title = "商户端编辑员工", businessType = BusinessType.UPDATE)
    @RepeatSubmit
    @PutMapping("/{userId}")
    public R<Void> edit(@NotNull(message = "用户ID不能为空") @PathVariable Long userId,
                        @Validated @RequestBody MerchantStaffBo bo) {
        return toAjax(xiyoMerchantService.updateStaff(userId, bo));
    }

    @Log(title = "商户端员工状态", businessType = BusinessType.UPDATE)
    @PutMapping("/{userId}/status")
    public R<Void> status(@NotNull(message = "用户ID不能为空") @PathVariable Long userId,
                          @Validated @RequestBody MerchantStaffStatusBo bo) {
        return toAjax(xiyoMerchantService.updateStaffStatus(userId, bo.getStatus()));
    }

    @Log(title = "商户端员工重置密码", businessType = BusinessType.UPDATE)
    @PutMapping("/{userId}/resetPassword")
    public R<Void> resetPassword(@NotNull(message = "用户ID不能为空") @PathVariable Long userId,
                                 @Validated @RequestBody MerchantStaffResetPasswordBo bo) {
        return toAjax(xiyoMerchantService.resetStaffPassword(userId, bo.getPassword()));
    }

}

