package org.dromara.xiye.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.dromara.common.core.domain.PageResult;
import org.dromara.common.core.utils.MapstructUtils;
import org.dromara.common.mybatis.core.page.PageQuery;
import org.dromara.common.mybatis.core.query.QueryBuilder;
import org.dromara.xiye.domain.AiRecognitionTask;
import org.dromara.xiye.domain.bo.AiRecognitionTaskBo;
import org.dromara.xiye.domain.vo.AiRecognitionTaskVo;
import org.dromara.xiye.mapper.AiRecognitionTaskMapper;
import org.dromara.xiye.service.IAiRecognitionTaskService;
import org.springframework.stereotype.Service;

import java.util.Collection;
import java.util.List;

/**
 * 西野序AI识别任务Service业务层处理
 *
 * @author Xiyo
 * @date 2026-06-16
 */
@Slf4j
@RequiredArgsConstructor
@Service
public class AiRecognitionTaskServiceImpl implements IAiRecognitionTaskService {

    private final AiRecognitionTaskMapper aiRecognitionTaskMapper;

    @Override
    public AiRecognitionTaskVo queryById(Long taskId) {
        return aiRecognitionTaskMapper.selectVoById(taskId);
    }

    @Override
    public PageResult<AiRecognitionTaskVo> queryPageList(AiRecognitionTaskBo bo, PageQuery pageQuery) {
        LambdaQueryWrapper<AiRecognitionTask> lqw = buildQueryWrapper(bo);
        Page<AiRecognitionTaskVo> result = aiRecognitionTaskMapper.selectVoPage(pageQuery.build(), lqw);
        return PageResult.build(result.getRecords(), result.getTotal());
    }

    @Override
    public List<AiRecognitionTaskVo> queryList(AiRecognitionTaskBo bo) {
        LambdaQueryWrapper<AiRecognitionTask> lqw = buildQueryWrapper(bo);
        return aiRecognitionTaskMapper.selectVoList(lqw);
    }

    private LambdaQueryWrapper<AiRecognitionTask> buildQueryWrapper(AiRecognitionTaskBo bo) {
        return QueryBuilder.lambda(AiRecognitionTask.class)
            .eqIfText(AiRecognitionTask::getTenantId, bo.getTenantId())
            .eqIfPresent(AiRecognitionTask::getStoreId, bo.getStoreId())
            .eqIfText(AiRecognitionTask::getTaskNo, bo.getTaskNo())
            .eqIfText(AiRecognitionTask::getSourceType, bo.getSourceType())
            .eqIfPresent(AiRecognitionTask::getImageCount, bo.getImageCount())
            .eqIfText(AiRecognitionTask::getStatus, bo.getStatus())
            .eqIfPresent(AiRecognitionTask::getAvgConfidence, bo.getAvgConfidence())
            .eqIfPresent(AiRecognitionTask::getQuotaCost, bo.getQuotaCost())
            .eqIfPresent(AiRecognitionTask::getOperatorId, bo.getOperatorId())
            .eqIfPresent(AiRecognitionTask::getConfirmTime, bo.getConfirmTime())
            .likeIfText(AiRecognitionTask::getRemark, bo.getRemark())
            .orderByDesc(AiRecognitionTask::getCreateTime)
            .build();
    }

    @Override
    public Boolean insertByBo(AiRecognitionTaskBo bo) {
        AiRecognitionTask add = MapstructUtils.convert(bo, AiRecognitionTask.class);
        validEntityBeforeSave(add);
        boolean flag = aiRecognitionTaskMapper.insert(add) > 0;
        if (flag) {
            bo.setTaskId(add.getTaskId());
        }
        return flag;
    }

    @Override
    public Boolean updateByBo(AiRecognitionTaskBo bo) {
        AiRecognitionTask update = MapstructUtils.convert(bo, AiRecognitionTask.class);
        validEntityBeforeSave(update);
        return aiRecognitionTaskMapper.updateById(update) > 0;
    }

    @Override
    public Boolean updateStatus(Long taskId, String status) {
        return aiRecognitionTaskMapper.lambda()
            .set(AiRecognitionTask::getStatus, status)
            .eq(AiRecognitionTask::getTaskId, taskId)
            .update();
    }

    private void validEntityBeforeSave(AiRecognitionTask entity) {
        // 可在此扩展通用业务校验
    }

    @Override
    public Boolean deleteWithValidByIds(Collection<Long> ids, Boolean isValid) {
        if (isValid) {
            // 可在此扩展删除前业务校验
        }
        return aiRecognitionTaskMapper.deleteByIds(ids) > 0;
    }

}
