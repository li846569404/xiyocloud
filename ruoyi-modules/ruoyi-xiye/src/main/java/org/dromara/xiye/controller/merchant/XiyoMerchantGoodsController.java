package org.dromara.xiye.controller.merchant;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.dromara.common.core.domain.PageResult;
import org.dromara.common.core.domain.R;
import org.dromara.common.log.annotation.Log;
import org.dromara.common.log.enums.BusinessType;
import org.dromara.common.mybatis.core.page.PageQuery;
import org.dromara.common.web.core.BaseController;
import org.dromara.xiye.domain.bo.MerchantGoodsFormBo;
import org.dromara.xiye.domain.bo.MerchantGoodsQueryBo;
import org.dromara.xiye.domain.bo.MerchantGoodsSkuSaveBo;
import org.dromara.xiye.domain.vo.GoodsCategoryVo;
import org.dromara.xiye.domain.vo.MerchantGoodsSkuVo;
import org.dromara.xiye.domain.vo.MerchantGoodsVo;
import org.dromara.xiye.domain.vo.MerchantStockLogVo;
import org.dromara.xiye.domain.vo.MerchantStockWarningVo;
import org.dromara.xiye.service.IXiyoMerchantService;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 西野序商户端商品库存。
 *
 * @author Xiyo
 */
@Validated
@RequiredArgsConstructor
@RestController
@RequestMapping("/xiye/merchant/goods")
public class XiyoMerchantGoodsController extends BaseController {

    private final IXiyoMerchantService xiyoMerchantService;

    @GetMapping("/list")
    public R<PageResult<MerchantGoodsVo>> list(MerchantGoodsQueryBo bo, PageQuery pageQuery) {
        return R.ok(xiyoMerchantService.queryGoodsPage(bo, pageQuery));
    }

    @GetMapping("/{spuId}")
    public R<MerchantGoodsVo> getInfo(@PathVariable Long spuId, MerchantGoodsQueryBo bo) {
        return R.ok(xiyoMerchantService.queryGoodsDetail(spuId, bo));
    }

    @GetMapping("/category/list")
    public R<List<GoodsCategoryVo>> categoryList() {
        return R.ok(xiyoMerchantService.queryGoodsCategories());
    }

    @Log(title = "西野序商户新增商品", businessType = BusinessType.INSERT)
    @PostMapping
    public R<Long> add(@Validated @RequestBody MerchantGoodsFormBo bo) {
        return R.ok(xiyoMerchantService.addGoods(bo));
    }

    @Log(title = "西野序商户编辑商品", businessType = BusinessType.UPDATE)
    @PutMapping("/{spuId}")
    public R<Void> edit(@PathVariable Long spuId, @Validated @RequestBody MerchantGoodsFormBo bo) {
        return toAjax(xiyoMerchantService.updateGoods(spuId, bo));
    }

    @Log(title = "西野序商户更新商品状态", businessType = BusinessType.UPDATE)
    @PutMapping("/{spuId}/status")
    public R<Void> updateStatus(@PathVariable Long spuId, @RequestBody MerchantGoodsFormBo bo) {
        return toAjax(xiyoMerchantService.updateGoodsStatus(spuId, bo.getStatus()));
    }

    @Log(title = "西野序商户维护商品SKU", businessType = BusinessType.UPDATE)
    @PutMapping("/{spuId}/sku")
    public R<Void> saveSku(@PathVariable Long spuId, @Valid @RequestBody MerchantGoodsSkuSaveBo bo) {
        return toAjax(xiyoMerchantService.saveGoodsSkus(spuId, bo));
    }

    @GetMapping("/sku/list")
    public R<PageResult<MerchantGoodsSkuVo>> skuList(MerchantGoodsQueryBo bo, PageQuery pageQuery) {
        return R.ok(xiyoMerchantService.queryGoodsSkuPage(bo, pageQuery));
    }

    @GetMapping("/stockLog/list")
    public R<PageResult<MerchantStockLogVo>> stockLogList(MerchantGoodsQueryBo bo, PageQuery pageQuery) {
        return R.ok(xiyoMerchantService.queryStockLogPage(bo, pageQuery));
    }

    @GetMapping("/stockWarning/list")
    public R<List<MerchantStockWarningVo>> stockWarningList(MerchantGoodsQueryBo bo) {
        return R.ok(xiyoMerchantService.queryStockWarnings(bo));
    }

}
