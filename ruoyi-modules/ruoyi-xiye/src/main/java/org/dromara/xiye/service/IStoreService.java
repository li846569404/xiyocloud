package org.dromara.xiye.service;

import org.dromara.common.core.domain.PageResult;
import org.dromara.common.mybatis.core.page.PageQuery;
import org.dromara.xiye.domain.bo.StoreBo;
import org.dromara.xiye.domain.vo.StoreVo;

import java.util.Collection;
import java.util.List;

/**
 * 西野序门店Service接口
 *
 * @author Xiyo
 * @date 2026-06-16
 */
public interface IStoreService {

    /**
     * 查询西野序门店
     *
     * @param storeId 主键
     * @return 西野序门店
     */
    StoreVo queryById(Long storeId);

    /**
     * 分页查询西野序门店列表
     *
     * @param bo        查询条件
     * @param pageQuery 分页参数
     * @return 西野序门店分页列表
     */
    PageResult<StoreVo> queryPageList(StoreBo bo, PageQuery pageQuery);

    /**
     * 查询符合条件的西野序门店列表
     *
     * @param bo 查询条件
     * @return 西野序门店列表
     */
    List<StoreVo> queryList(StoreBo bo);

    /**
     * 新增西野序门店
     *
     * @param bo 西野序门店
     * @return 是否新增成功
     */
    Boolean insertByBo(StoreBo bo);

    /**
     * 修改西野序门店
     *
     * @param bo 西野序门店
     * @return 是否修改成功
     */
    Boolean updateByBo(StoreBo bo);

    /**
     * 修改西野序门店状态
     *
     * @param storeId 主键
     * @param status  状态值
     * @return 是否修改成功
     */
    Boolean updateStatus(Long storeId, String status);

    /**
     * 校验并批量删除西野序门店信息
     *
     * @param ids     待删除的主键集合
     * @param isValid 是否进行有效性校验
     * @return 是否删除成功
     */
    Boolean deleteWithValidByIds(Collection<Long> ids, Boolean isValid);

}
