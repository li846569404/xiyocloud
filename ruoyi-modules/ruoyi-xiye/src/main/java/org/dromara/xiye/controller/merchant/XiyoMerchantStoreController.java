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
import org.dromara.xiye.domain.bo.MerchantStoreBo;
import org.dromara.xiye.domain.bo.MerchantStoreQueryBo;
import org.dromara.xiye.domain.bo.PlatformStatusBo;
import org.dromara.xiye.domain.vo.StoreVo;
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
 * 西野序商户端门店管理。
 *
 * @author Xiyo
 */
@Validated
@RequiredArgsConstructor
@RestController
@RequestMapping("/xiye/merchant/store")
public class XiyoMerchantStoreController extends BaseController {

    private final IXiyoMerchantService xiyoMerchantService;

    @GetMapping("/list")
    public R<PageResult<StoreVo>> list(MerchantStoreQueryBo bo, PageQuery pageQuery) {
        return R.ok(xiyoMerchantService.queryStorePage(bo, pageQuery));
    }

    @GetMapping("/{storeId}")
    public R<StoreVo> getInfo(@NotNull(message = "门店ID不能为空") @PathVariable Long storeId) {
        return R.ok(xiyoMerchantService.queryStore(storeId));
    }

    @Log(title = "商户端新增门店", businessType = BusinessType.INSERT)
    @RepeatSubmit
    @PostMapping
    public R<Void> add(@Validated @RequestBody MerchantStoreBo bo) {
        return toAjax(xiyoMerchantService.addStore(bo));
    }

    @Log(title = "商户端编辑门店", businessType = BusinessType.UPDATE)
    @RepeatSubmit
    @PutMapping("/{storeId}")
    public R<Void> edit(@NotNull(message = "门店ID不能为空") @PathVariable Long storeId,
                        @Validated @RequestBody MerchantStoreBo bo) {
        return toAjax(xiyoMerchantService.updateStore(storeId, bo));
    }

    @Log(title = "商户端门店状态", businessType = BusinessType.UPDATE)
    @PutMapping("/{storeId}/status")
    public R<Void> status(@NotNull(message = "门店ID不能为空") @PathVariable Long storeId,
                          @Validated @RequestBody PlatformStatusBo bo) {
        return toAjax(xiyoMerchantService.updateStoreStatus(storeId, bo.getStatus()));
    }

    @Log(title = "商户端默认门店", businessType = BusinessType.UPDATE)
    @PutMapping("/{storeId}/default")
    public R<Void> setDefault(@NotNull(message = "门店ID不能为空") @PathVariable Long storeId) {
        return toAjax(xiyoMerchantService.setDefaultStore(storeId));
    }

}
