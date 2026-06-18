package org.dromara.xiye.service;

import org.dromara.common.core.domain.PageResult;
import org.dromara.common.mybatis.core.page.PageQuery;
import org.dromara.xiye.domain.bo.GoodsSpuBo;
import org.dromara.xiye.domain.vo.GoodsSpuVo;

import java.util.Collection;
import java.util.List;

/**
 * 西野序商品SPUService接口
 *
 * @author Xiyo
 * @date 2026-06-16
 */
public interface IGoodsSpuService {

    /**
     * 查询西野序商品SPU
     *
     * @param spuId 主键
     * @return 西野序商品SPU
     */
    GoodsSpuVo queryById(Long spuId);

    /**
     * 分页查询西野序商品SPU列表
     *
     * @param bo        查询条件
     * @param pageQuery 分页参数
     * @return 西野序商品SPU分页列表
     */
    PageResult<GoodsSpuVo> queryPageList(GoodsSpuBo bo, PageQuery pageQuery);

    /**
     * 查询符合条件的西野序商品SPU列表
     *
     * @param bo 查询条件
     * @return 西野序商品SPU列表
     */
    List<GoodsSpuVo> queryList(GoodsSpuBo bo);

    /**
     * 新增西野序商品SPU
     *
     * @param bo 西野序商品SPU
     * @return 是否新增成功
     */
    Boolean insertByBo(GoodsSpuBo bo);

    /**
     * 修改西野序商品SPU
     *
     * @param bo 西野序商品SPU
     * @return 是否修改成功
     */
    Boolean updateByBo(GoodsSpuBo bo);

    /**
     * 修改西野序商品SPU状态
     *
     * @param spuId  主键
     * @param status 状态值
     * @return 是否修改成功
     */
    Boolean updateStatus(Long spuId, String status);

    /**
     * 校验并批量删除西野序商品SPU信息
     *
     * @param ids     待删除的主键集合
     * @param isValid 是否进行有效性校验
     * @return 是否删除成功
     */
    Boolean deleteWithValidByIds(Collection<Long> ids, Boolean isValid);

}
