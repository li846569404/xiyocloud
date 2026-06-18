package org.dromara.xiye.controller.merchant;

import lombok.RequiredArgsConstructor;
import org.dromara.common.core.domain.R;
import org.dromara.common.web.core.BaseController;
import org.dromara.xiye.domain.vo.MerchantContextVo;
import org.dromara.xiye.domain.vo.StoreVo;
import org.dromara.xiye.service.IXiyoMerchantService;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 西野序商户端当前上下文。
 *
 * @author Xiyo
 */
@Validated
@RequiredArgsConstructor
@RestController
@RequestMapping("/xiye/merchant")
public class XiyoMerchantContextController extends BaseController {

    private final IXiyoMerchantService xiyoMerchantService;

    /**
     * 获取当前登录用户的商户和门店上下文。
     */
    @GetMapping("/context")
    public R<MerchantContextVo> context() {
        return R.ok(xiyoMerchantService.queryContext());
    }

    /**
     * 获取当前用户可访问门店。
     */
    @GetMapping("/store/myStores")
    public R<List<StoreVo>> myStores() {
        return R.ok(xiyoMerchantService.queryMyStores());
    }

}

