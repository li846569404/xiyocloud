package org.dromara.xiye.service;

import org.dromara.common.core.domain.PageResult;
import org.dromara.common.mybatis.core.page.PageQuery;
import org.dromara.xiye.domain.bo.MerchantDashboardQueryBo;
import org.dromara.xiye.domain.bo.MerchantGoodsFormBo;
import org.dromara.xiye.domain.bo.MerchantGoodsQueryBo;
import org.dromara.xiye.domain.bo.MerchantGoodsSkuSaveBo;
import org.dromara.xiye.domain.bo.MerchantStaffBo;
import org.dromara.xiye.domain.bo.MerchantStaffQueryBo;
import org.dromara.xiye.domain.bo.MerchantStoreBo;
import org.dromara.xiye.domain.bo.MerchantStoreQueryBo;
import org.dromara.xiye.domain.vo.MerchantContextVo;
import org.dromara.xiye.domain.vo.MerchantDashboardSummaryVo;
import org.dromara.xiye.domain.vo.MerchantGoodsSkuVo;
import org.dromara.xiye.domain.vo.MerchantGoodsVo;
import org.dromara.xiye.domain.vo.MerchantStaffVo;
import org.dromara.xiye.domain.vo.MerchantStockLogVo;
import org.dromara.xiye.domain.vo.MerchantStockWarningVo;
import org.dromara.xiye.domain.vo.GoodsCategoryVo;
import org.dromara.xiye.domain.vo.StoreVo;

import java.util.List;

/**
 * 西野序商户端经营服务。
 *
 * @author Xiyo
 */
public interface IXiyoMerchantService {

    MerchantContextVo queryContext();

    List<StoreVo> queryMyStores();

    PageResult<StoreVo> queryStorePage(MerchantStoreQueryBo bo, PageQuery pageQuery);

    StoreVo queryStore(Long storeId);

    Boolean addStore(MerchantStoreBo bo);

    Boolean updateStore(Long storeId, MerchantStoreBo bo);

    Boolean updateStoreStatus(Long storeId, String status);

    Boolean setDefaultStore(Long storeId);

    PageResult<MerchantStaffVo> queryStaffPage(MerchantStaffQueryBo bo, PageQuery pageQuery);

    MerchantStaffVo queryStaff(Long userId);

    Boolean addStaff(MerchantStaffBo bo);

    Boolean updateStaff(Long userId, MerchantStaffBo bo);

    Boolean updateStaffStatus(Long userId, String status);

    Boolean resetStaffPassword(Long userId, String password);

    MerchantDashboardSummaryVo queryDashboardSummary(MerchantDashboardQueryBo bo);

    PageResult<MerchantGoodsVo> queryGoodsPage(MerchantGoodsQueryBo bo, PageQuery pageQuery);

    MerchantGoodsVo queryGoodsDetail(Long spuId, MerchantGoodsQueryBo bo);

    List<GoodsCategoryVo> queryGoodsCategories();

    Long addGoods(MerchantGoodsFormBo bo);

    Boolean updateGoods(Long spuId, MerchantGoodsFormBo bo);

    Boolean updateGoodsStatus(Long spuId, String status);

    Boolean saveGoodsSkus(Long spuId, MerchantGoodsSkuSaveBo bo);

    PageResult<MerchantGoodsSkuVo> queryGoodsSkuPage(MerchantGoodsQueryBo bo, PageQuery pageQuery);

    PageResult<MerchantStockLogVo> queryStockLogPage(MerchantGoodsQueryBo bo, PageQuery pageQuery);

    List<MerchantStockWarningVo> queryStockWarnings(MerchantGoodsQueryBo bo);

}
