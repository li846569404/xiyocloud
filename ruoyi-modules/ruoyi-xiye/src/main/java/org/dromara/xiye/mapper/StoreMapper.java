package org.dromara.xiye.mapper;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.apache.ibatis.annotations.Param;
import org.dromara.common.mybatis.core.mapper.BaseMapperPlus;
import org.dromara.xiye.domain.Store;
import org.dromara.xiye.domain.bo.PlatformStoreQueryBo;
import org.dromara.xiye.domain.vo.PlatformStoreVo;
import org.dromara.xiye.domain.vo.StoreVo;

/**
 * 西野序门店Mapper接口
 *
 * @author Xiyo
 * @date 2026-06-16
 */
public interface StoreMapper extends BaseMapperPlus<Store, StoreVo> {

    Page<PlatformStoreVo> selectPlatformStorePage(@Param("page") Page<PlatformStoreVo> page,
                                                  @Param("bo") PlatformStoreQueryBo bo);

    PlatformStoreVo selectPlatformStoreDetail(@Param("storeId") Long storeId);

}
