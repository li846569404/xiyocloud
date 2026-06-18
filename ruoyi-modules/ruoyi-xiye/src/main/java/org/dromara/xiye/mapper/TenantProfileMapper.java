package org.dromara.xiye.mapper;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.apache.ibatis.annotations.Param;
import org.dromara.common.mybatis.core.mapper.BaseMapperPlus;
import org.dromara.xiye.domain.TenantProfile;
import org.dromara.xiye.domain.bo.PlatformMerchantQueryBo;
import org.dromara.xiye.domain.vo.PlatformMerchantDetailVo;
import org.dromara.xiye.domain.vo.PlatformMerchantListVo;
import org.dromara.xiye.domain.vo.TenantProfileVo;

/**
 * 西野序商户档案Mapper接口
 *
 * @author Xiyo
 */
public interface TenantProfileMapper extends BaseMapperPlus<TenantProfile, TenantProfileVo> {

    /**
     * 分页查询平台商户聚合列表。
     *
     * @param page 分页参数
     * @param bo 查询条件
     * @return 商户分页列表
     */
    Page<PlatformMerchantListVo> selectPlatformMerchantPage(@Param("page") Page<TenantProfile> page,
                                                            @Param("bo") PlatformMerchantQueryBo bo);

    /**
     * 查询平台商户聚合详情。
     *
     * @param profileId 商户档案ID
     * @return 商户详情
     */
    PlatformMerchantDetailVo selectPlatformMerchantDetail(@Param("profileId") Long profileId);
}
