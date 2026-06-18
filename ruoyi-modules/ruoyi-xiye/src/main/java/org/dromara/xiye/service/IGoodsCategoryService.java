package org.dromara.xiye.service;

import org.dromara.xiye.domain.bo.GoodsCategoryBo;
import org.dromara.xiye.domain.vo.GoodsCategoryVo;

import java.util.Collection;
import java.util.List;

/**
 * 西野序商品分类Service接口
 *
 * @author Xiyo
 * @date 2026-06-16
 */
public interface IGoodsCategoryService {

    /**
     * 查询西野序商品分类
     *
     * @param categoryId 主键
     * @return 西野序商品分类
     */
    GoodsCategoryVo queryById(Long categoryId);

    /**
     * 查询符合条件的西野序商品分类列表
     *
     * @param bo 查询条件
     * @return 西野序商品分类列表
     */
    List<GoodsCategoryVo> queryList(GoodsCategoryBo bo);

    /**
     * 新增西野序商品分类
     *
     * @param bo 西野序商品分类
     * @return 是否新增成功
     */
    Boolean insertByBo(GoodsCategoryBo bo);

    /**
     * 修改西野序商品分类
     *
     * @param bo 西野序商品分类
     * @return 是否修改成功
     */
    Boolean updateByBo(GoodsCategoryBo bo);

    /**
     * 修改西野序商品分类状态
     *
     * @param categoryId 主键
     * @param status     状态值
     * @return 是否修改成功
     */
    Boolean updateStatus(Long categoryId, String status);

    /**
     * 调整西野序商品分类排序
     *
     * @param categoryId 主键
     * @param sortValue  排序值
     * @return 是否修改成功
     */
    Boolean updateSort(Long categoryId, Integer sortValue);

    /**
     * 校验并批量删除西野序商品分类信息
     *
     * @param ids     待删除的主键集合
     * @param isValid 是否进行有效性校验
     * @return 是否删除成功
     */
    Boolean deleteWithValidByIds(Collection<Long> ids, Boolean isValid);

}
