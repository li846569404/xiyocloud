package org.dromara.xiye.service;

import org.dromara.common.core.domain.PageResult;
import org.dromara.common.mybatis.core.page.PageQuery;
import org.dromara.xiye.domain.bo.PlatformMerchantEditBo;
import org.dromara.xiye.domain.bo.PlatformMerchantQueryBo;
import org.dromara.xiye.domain.bo.PlatformMerchantRegisterBo;
import org.dromara.xiye.domain.vo.PlatformMerchantDetailVo;
import org.dromara.xiye.domain.vo.PlatformMerchantListVo;
import org.dromara.xiye.domain.vo.PlatformMerchantRegisterVo;

/**
 * 西野序平台商户开通Service接口
 *
 * @author Xiyo
 */
public interface IXiyoPlatformMerchantService {

    /**
     * 分页查询平台商户列表。
     *
     * @param bo 查询条件
     * @param pageQuery 分页参数
     * @return 商户分页列表
     */
    PageResult<PlatformMerchantListVo> queryPageList(PlatformMerchantQueryBo bo, PageQuery pageQuery);

    /**
     * 查询平台商户详情。
     *
     * @param profileId 商户档案ID
     * @return 商户详情
     */
    PlatformMerchantDetailVo queryDetail(Long profileId);

    /**
     * 平台注册开通商户。
     *
     * @param bo 注册开通参数
     * @return 注册结果
     */
    PlatformMerchantRegisterVo register(PlatformMerchantRegisterBo bo);

    /**
     * 修改平台商户基础信息与权益快照。
     *
     * @param profileId 商户档案ID
     * @param bo 编辑参数
     * @return 是否修改成功
     */
    Boolean updateMerchant(Long profileId, PlatformMerchantEditBo bo);

    /**
     * 修改平台商户状态。
     *
     * @param profileId 商户档案ID
     * @param status 状态值
     * @return 是否修改成功
     */
    Boolean updateStatus(Long profileId, String status);

}
