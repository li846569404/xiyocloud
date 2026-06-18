package org.dromara.xiye.controller.merchant;

import lombok.RequiredArgsConstructor;
import org.dromara.common.core.domain.R;
import org.dromara.common.web.core.BaseController;
import org.dromara.xiye.domain.bo.MerchantDashboardQueryBo;
import org.dromara.xiye.domain.vo.MerchantDashboardSummaryVo;
import org.dromara.xiye.service.IXiyoMerchantService;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 西野序商户端工作台。
 *
 * @author Xiyo
 */
@Validated
@RequiredArgsConstructor
@RestController
@RequestMapping("/xiye/merchant/dashboard")
public class XiyoMerchantDashboardController extends BaseController {

    private final IXiyoMerchantService xiyoMerchantService;

    @GetMapping("/summary")
    public R<MerchantDashboardSummaryVo> summary(MerchantDashboardQueryBo bo) {
        return R.ok(xiyoMerchantService.queryDashboardSummary(bo));
    }

}

