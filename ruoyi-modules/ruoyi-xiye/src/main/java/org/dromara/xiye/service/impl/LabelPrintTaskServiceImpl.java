package org.dromara.xiye.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.dromara.common.core.domain.PageResult;
import org.dromara.common.core.utils.MapstructUtils;
import org.dromara.common.mybatis.core.page.PageQuery;
import org.dromara.common.mybatis.core.query.QueryBuilder;
import org.dromara.xiye.domain.LabelPrintTask;
import org.dromara.xiye.domain.bo.LabelPrintTaskBo;
import org.dromara.xiye.domain.vo.LabelPrintTaskVo;
import org.dromara.xiye.mapper.LabelPrintTaskMapper;
import org.dromara.xiye.service.ILabelPrintTaskService;
import org.springframework.stereotype.Service;

import java.util.Collection;
import java.util.List;

/**
 * 西野序标签打印任务Service业务层处理
 *
 * @author Xiyo
 * @date 2026-06-16
 */
@Slf4j
@RequiredArgsConstructor
@Service
public class LabelPrintTaskServiceImpl implements ILabelPrintTaskService {

    private final LabelPrintTaskMapper labelPrintTaskMapper;

    @Override
    public LabelPrintTaskVo queryById(Long taskId) {
        return labelPrintTaskMapper.selectVoById(taskId);
    }

    @Override
    public PageResult<LabelPrintTaskVo> queryPageList(LabelPrintTaskBo bo, PageQuery pageQuery) {
        LambdaQueryWrapper<LabelPrintTask> lqw = buildQueryWrapper(bo);
        Page<LabelPrintTaskVo> result = labelPrintTaskMapper.selectVoPage(pageQuery.build(), lqw);
        return PageResult.build(result.getRecords(), result.getTotal());
    }

    @Override
    public List<LabelPrintTaskVo> queryList(LabelPrintTaskBo bo) {
        LambdaQueryWrapper<LabelPrintTask> lqw = buildQueryWrapper(bo);
        return labelPrintTaskMapper.selectVoList(lqw);
    }

    private LambdaQueryWrapper<LabelPrintTask> buildQueryWrapper(LabelPrintTaskBo bo) {
        return QueryBuilder.lambda(LabelPrintTask.class)
            .eqIfText(LabelPrintTask::getTenantId, bo.getTenantId())
            .eqIfPresent(LabelPrintTask::getStoreId, bo.getStoreId())
            .eqIfText(LabelPrintTask::getTaskNo, bo.getTaskNo())
            .eqIfText(LabelPrintTask::getSourceType, bo.getSourceType())
            .eqIfPresent(LabelPrintTask::getSourceId, bo.getSourceId())
            .eqIfPresent(LabelPrintTask::getTemplateId, bo.getTemplateId())
            .eqIfPresent(LabelPrintTask::getTotalQty, bo.getTotalQty())
            .eqIfPresent(LabelPrintTask::getPrintedQty, bo.getPrintedQty())
            .eqIfText(LabelPrintTask::getStatus, bo.getStatus())
            .likeIfText(LabelPrintTask::getFailReason, bo.getFailReason())
            .eqIfPresent(LabelPrintTask::getOperatorId, bo.getOperatorId())
            .orderByDesc(LabelPrintTask::getCreateTime)
            .build();
    }

    @Override
    public Boolean insertByBo(LabelPrintTaskBo bo) {
        LabelPrintTask add = MapstructUtils.convert(bo, LabelPrintTask.class);
        validEntityBeforeSave(add);
        boolean flag = labelPrintTaskMapper.insert(add) > 0;
        if (flag) {
            bo.setTaskId(add.getTaskId());
        }
        return flag;
    }

    @Override
    public Boolean updateByBo(LabelPrintTaskBo bo) {
        LabelPrintTask update = MapstructUtils.convert(bo, LabelPrintTask.class);
        validEntityBeforeSave(update);
        return labelPrintTaskMapper.updateById(update) > 0;
    }

    @Override
    public Boolean updateStatus(Long taskId, String status) {
        return labelPrintTaskMapper.lambda()
            .set(LabelPrintTask::getStatus, status)
            .eq(LabelPrintTask::getTaskId, taskId)
            .update();
    }

    private void validEntityBeforeSave(LabelPrintTask entity) {
        // 可在此扩展通用业务校验
    }

    @Override
    public Boolean deleteWithValidByIds(Collection<Long> ids, Boolean isValid) {
        if (isValid) {
            // 可在此扩展删除前业务校验
        }
        return labelPrintTaskMapper.deleteByIds(ids) > 0;
    }

}
