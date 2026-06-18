package org.dromara.xiye.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.dromara.common.core.domain.PageResult;
import org.dromara.common.core.utils.MapstructUtils;
import org.dromara.common.mybatis.core.page.PageQuery;
import org.dromara.common.mybatis.core.query.QueryBuilder;
import org.dromara.xiye.domain.AiRecognitionImage;
import org.dromara.xiye.domain.bo.AiRecognitionImageBo;
import org.dromara.xiye.domain.vo.AiRecognitionImageVo;
import org.dromara.xiye.mapper.AiRecognitionImageMapper;
import org.dromara.xiye.service.IAiRecognitionImageService;
import org.springframework.stereotype.Service;

import java.util.Collection;
import java.util.List;

/**
 * 西野序AI识别图片Service业务层处理
 *
 * @author Xiyo
 * @date 2026-06-16
 */
@Slf4j
@RequiredArgsConstructor
@Service
public class AiRecognitionImageServiceImpl implements IAiRecognitionImageService {

    private final AiRecognitionImageMapper aiRecognitionImageMapper;

    @Override
    public AiRecognitionImageVo queryById(Long imageId) {
        return aiRecognitionImageMapper.selectVoById(imageId);
    }

    @Override
    public PageResult<AiRecognitionImageVo> queryPageList(AiRecognitionImageBo bo, PageQuery pageQuery) {
        LambdaQueryWrapper<AiRecognitionImage> lqw = buildQueryWrapper(bo);
        Page<AiRecognitionImageVo> result = aiRecognitionImageMapper.selectVoPage(pageQuery.build(), lqw);
        return PageResult.build(result.getRecords(), result.getTotal());
    }

    @Override
    public List<AiRecognitionImageVo> queryList(AiRecognitionImageBo bo) {
        LambdaQueryWrapper<AiRecognitionImage> lqw = buildQueryWrapper(bo);
        return aiRecognitionImageMapper.selectVoList(lqw);
    }

    private LambdaQueryWrapper<AiRecognitionImage> buildQueryWrapper(AiRecognitionImageBo bo) {
        return QueryBuilder.lambda(AiRecognitionImage.class)
            .eqIfText(AiRecognitionImage::getTenantId, bo.getTenantId())
            .eqIfPresent(AiRecognitionImage::getTaskId, bo.getTaskId())
            .eqIfPresent(AiRecognitionImage::getImageSort, bo.getImageSort())
            .eqIfPresent(AiRecognitionImage::getOssId, bo.getOssId())
            .eqIfText(AiRecognitionImage::getImageUrl, bo.getImageUrl())
            .eqIfText(AiRecognitionImage::getStatus, bo.getStatus())
            .likeIfText(AiRecognitionImage::getFailReason, bo.getFailReason())
            .likeIfText(AiRecognitionImage::getRemark, bo.getRemark())
            .orderByDesc(AiRecognitionImage::getCreateTime)
            .build();
    }

    @Override
    public Boolean insertByBo(AiRecognitionImageBo bo) {
        AiRecognitionImage add = MapstructUtils.convert(bo, AiRecognitionImage.class);
        validEntityBeforeSave(add);
        boolean flag = aiRecognitionImageMapper.insert(add) > 0;
        if (flag) {
            bo.setImageId(add.getImageId());
        }
        return flag;
    }

    @Override
    public Boolean updateByBo(AiRecognitionImageBo bo) {
        AiRecognitionImage update = MapstructUtils.convert(bo, AiRecognitionImage.class);
        validEntityBeforeSave(update);
        return aiRecognitionImageMapper.updateById(update) > 0;
    }

    @Override
    public Boolean updateStatus(Long imageId, String status) {
        return aiRecognitionImageMapper.lambda()
            .set(AiRecognitionImage::getStatus, status)
            .eq(AiRecognitionImage::getImageId, imageId)
            .update();
    }

    private void validEntityBeforeSave(AiRecognitionImage entity) {
        // 可在此扩展通用业务校验
    }

    @Override
    public Boolean deleteWithValidByIds(Collection<Long> ids, Boolean isValid) {
        if (isValid) {
            // 可在此扩展删除前业务校验
        }
        return aiRecognitionImageMapper.deleteByIds(ids) > 0;
    }

}
