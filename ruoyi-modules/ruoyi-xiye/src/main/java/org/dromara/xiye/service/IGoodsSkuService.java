package org.dromara.xiye.service;

import org.dromara.common.core.domain.PageResult;
import org.dromara.common.mybatis.core.page.PageQuery;
import org.dromara.xiye.domain.bo.GoodsSkuBo;
import org.dromara.xiye.domain.vo.GoodsSkuVo;

import java.util.Collection;
import java.util.List;

/**
 * 西野序商品SKUService接口
 *
 * @author Xiyo
 * @date 2026-06-16
 */
public interface IGoodsSkuService {

    /**
     * 查询西野序商品SKU
     *
     * @param skuId 主键
     * @return 西野序商品SKU
     */
    GoodsSkuVo queryById(Long skuId);

    /**
     * 分页查询西野序商品SKU列表
     *
     * @param bo        查询条件
     * @param pageQuery 分页参数
     * @return 西野序商品SKU分页列表
     */
    PageResult<GoodsSkuVo> queryPageList(GoodsSkuBo bo, PageQuery pageQuery);

    /**
     * 查询符合条件的西野序商品SKU列表
     *
     * @param bo 查询条件
     * @return 西野序商品SKU列表
     */
    List<GoodsSkuVo> queryList(GoodsSkuBo bo);

    /**
     * 新增西野序商品SKU
     *
     * @param bo 西野序商品SKU
     * @return 是否新增成功
     */
    Boolean insertByBo(GoodsSkuBo bo);

    /**
     * 修改西野序商品SKU
     *
     * @param bo 西野序商品SKU
     * @return 是否修改成功
     */
    Boolean updateByBo(GoodsSkuBo bo);

    /**
     * 修改西野序商品SKU状态
     *
     * @param skuId  主键
     * @param status 状态值
     * @return 是否修改成功
     */
    Boolean updateStatus(Long skuId, String status);

    /**
     * 校验并批量删除西野序商品SKU信息
     *
     * @param ids     待删除的主键集合
     * @param isValid 是否进行有效性校验
     * @return 是否删除成功
     */
    Boolean deleteWithValidByIds(Collection<Long> ids, Boolean isValid);

}
