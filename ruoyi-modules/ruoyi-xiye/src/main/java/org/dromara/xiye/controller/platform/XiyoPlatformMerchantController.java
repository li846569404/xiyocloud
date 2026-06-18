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
import org.dromara.xiye.domain.bo.PlatformMerchantEditBo;
import org.dromara.xiye.domain.bo.PlatformMerchantQueryBo;
import org.dromara.xiye.domain.bo.PlatformMerchantRegisterBo;
import org.dromara.xiye.domain.bo.PlatformMerchantStatusBo;
import org.dromara.xiye.domain.vo.PlatformMerchantDetailVo;
import org.dromara.xiye.domain.vo.PlatformMerchantListVo;
import org.dromara.xiye.domain.vo.PlatformMerchantRegisterVo;
import org.dromara.xiye.service.IXiyoPlatformMerchantService;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 西野序平台商户管理
 *
 * @author Xiyo
 */
@Validated
@RequiredArgsConstructor
@RestController
@RequestMapping("/xiye/platform/merchant")
public class XiyoPlatformMerchantController extends BaseController {

    private final IXiyoPlatformMerchantService platformMerchantService;

    /**
     * 查询平台商户列表。
     *
     * @param bo 查询条件
     * @param pageQuery 分页参数
     * @return 商户分页列表
     */
    @SaCheckPermission("xiye:platformMerchant:list")
    @GetMapping("/list")
    public R<PageResult<PlatformMerchantListVo>> list(PlatformMerchantQueryBo bo, PageQuery pageQuery) {
        return R.ok(platformMerchantService.queryPageList(bo, pageQuery));
    }

    /**
     * 查询平台商户详情。
     *
     * @param profileId 商户档案ID
     * @return 商户详情
     */
    @SaCheckPermission("xiye:platformMerchant:query")
    @GetMapping("/{profileId}")
    public R<PlatformMerchantDetailVo> getInfo(@NotNull(message = "主键不能为空") @PathVariable Long profileId) {
        return R.ok(platformMerchantService.queryDetail(profileId));
    }

    /**
     * 平台注册开通商户。
     *
     * @param bo 注册开通参数
     * @return 注册结果
     */
    @SaCheckPermission("xiye:platformMerchant:add")
    @Log(title = "西野序平台商户开通", businessType = BusinessType.INSERT, isSaveResponseData = false)
    @PostMapping("/register")
    public R<PlatformMerchantRegisterVo> register(@Validated @RequestBody PlatformMerchantRegisterBo bo) {
        return R.ok(platformMerchantService.register(bo));
    }

    /**
     * 修改平台商户基础信息。
     *
     * @param profileId 商户档案ID
     * @param bo 编辑参数
     * @return 操作结果
     */
    @SaCheckPermission("xiye:platformMerchant:edit")
    @Log(title = "西野序平台商户信息", businessType = BusinessType.UPDATE)
    @RepeatSubmit()
    @PutMapping("/{profileId}")
    public R<Void> edit(@NotNull(message = "主键不能为空") @PathVariable Long profileId,
                        @Validated @RequestBody PlatformMerchantEditBo bo) {
        return toAjax(platformMerchantService.updateMerchant(profileId, bo));
    }

    /**
     * 修改平台商户状态。
     *
     * @param profileId 商户档案ID
     * @param bo 状态参数
     * @return 操作结果
     */
    @SaCheckPermission("xiye:platformMerchant:edit")
    @Log(title = "西野序平台商户状态", businessType = BusinessType.UPDATE)
    @RepeatSubmit()
    @PutMapping("/{profileId}/status")
    public R<Void> changeStatus(@NotNull(message = "主键不能为空") @PathVariable Long profileId,
                                @Validated @RequestBody PlatformMerchantStatusBo bo) {
        return toAjax(platformMerchantService.updateStatus(profileId, bo.getStatus()));
    }

}
