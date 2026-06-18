package org.dromara.xiye.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.dromara.common.core.domain.PageResult;
import org.dromara.common.core.exception.ServiceException;
import org.dromara.common.core.utils.MapstructUtils;
import org.dromara.common.mybatis.core.page.PageQuery;
import org.dromara.common.mybatis.core.query.QueryBuilder;
import org.dromara.xiye.domain.AiRecognitionItem;
import org.dromara.xiye.domain.AiRecognitionTask;
import org.dromara.xiye.domain.bo.AiRecognitionItemBatchUpdateBo;
import org.dromara.xiye.domain.bo.AiRecognitionItemBo;
import org.dromara.xiye.domain.bo.AiRecognitionItemUpdateBo;
import org.dromara.xiye.domain.vo.AiRecognitionItemVo;
import org.dromara.xiye.mapper.AiRecognitionItemMapper;
import org.dromara.xiye.mapper.AiRecognitionTaskMapper;
import org.dromara.xiye.service.IAiRecognitionItemService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * 西野序AI识别明细Service业务层处理
 *
 * @author Xiyo
 * @date 2026-06-16
 */
@Slf4j
@RequiredArgsConstructor
@Service
public class AiRecognitionItemServiceImpl implements IAiRecognitionItemService {

    private static final String TASK_STATUS_WAIT_CONFIRM = "wait_confirm";
    private static final String ITEM_CONFIRM_STATUS_WAIT = "wait_confirm";
    private static final String MANUAL_EDITED_YES = "Y";

    private final AiRecognitionItemMapper aiRecognitionItemMapper;
    private final AiRecognitionTaskMapper aiRecognitionTaskMapper;

    @Override
    public AiRecognitionItemVo queryById(Long itemId) {
        return aiRecognitionItemMapper.selectVoById(itemId);
    }

    @Override
    public PageResult<AiRecognitionItemVo> queryPageList(AiRecognitionItemBo bo, PageQuery pageQuery) {
        LambdaQueryWrapper<AiRecognitionItem> lqw = buildQueryWrapper(bo);
        Page<AiRecognitionItemVo> result = aiRecognitionItemMapper.selectVoPage(pageQuery.build(), lqw);
        return PageResult.build(result.getRecords(), result.getTotal());
    }

    @Override
    public List<AiRecognitionItemVo> queryList(AiRecognitionItemBo bo) {
        LambdaQueryWrapper<AiRecognitionItem> lqw = buildQueryWrapper(bo);
        return aiRecognitionItemMapper.selectVoList(lqw);
    }

    private LambdaQueryWrapper<AiRecognitionItem> buildQueryWrapper(AiRecognitionItemBo bo) {
        return QueryBuilder.lambda(AiRecognitionItem.class)
            .eqIfText(AiRecognitionItem::getTenantId, bo.getTenantId())
            .eqIfPresent(AiRecognitionItem::getTaskId, bo.getTaskId())
            .eqIfPresent(AiRecognitionItem::getImageId, bo.getImageId())
            .likeIfText(AiRecognitionItem::getGoodsName, bo.getGoodsName())
            .eqIfText(AiRecognitionItem::getStyleNo, bo.getStyleNo())
            .eqIfText(AiRecognitionItem::getColorName, bo.getColorName())
            .eqIfText(AiRecognitionItem::getSizeName, bo.getSizeName())
            .eqIfPresent(AiRecognitionItem::getQty, bo.getQty())
            .eqIfPresent(AiRecognitionItem::getCostPrice, bo.getCostPrice())
            .eqIfPresent(AiRecognitionItem::getSalePrice, bo.getSalePrice())
            .eqIfPresent(AiRecognitionItem::getTagPrice, bo.getTagPrice())
            .eqIfPresent(AiRecognitionItem::getConfidence, bo.getConfidence())
            .eqIfText(AiRecognitionItem::getConfidenceJson, bo.getConfidenceJson())
            .eqIfText(AiRecognitionItem::getManualEdited, bo.getManualEdited())
            .eqIfText(AiRecognitionItem::getConfirmStatus, bo.getConfirmStatus())
            .likeIfText(AiRecognitionItem::getRemark, bo.getRemark())
            .orderByDesc(AiRecognitionItem::getCreateTime)
            .build();
    }

    @Override
    public Boolean insertByBo(AiRecognitionItemBo bo) {
        AiRecognitionItem add = MapstructUtils.convert(bo, AiRecognitionItem.class);
        validEntityBeforeSave(add);
        boolean flag = aiRecognitionItemMapper.insert(add) > 0;
        if (flag) {
            bo.setItemId(add.getItemId());
        }
        return flag;
    }

    @Override
    public Boolean updateByBo(AiRecognitionItemBo bo) {
        AiRecognitionItem update = MapstructUtils.convert(bo, AiRecognitionItem.class);
        validEntityBeforeSave(update);
        return aiRecognitionItemMapper.updateById(update) > 0;
    }

    /**
     * 批量保存人工校对后的 AI 识别明细。
     *
     * @param bo 批量编辑对象
     * @return 保存后的识别明细
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public List<AiRecognitionItemVo> batchUpdateItems(AiRecognitionItemBatchUpdateBo bo) {
        AiRecognitionTask task = aiRecognitionTaskMapper.selectById(bo.getTaskId());
        if (task == null) {
            throw new ServiceException("AI识别任务不存在");
        }
        if (!TASK_STATUS_WAIT_CONFIRM.equals(task.getStatus())) {
            throw new ServiceException("只有待确认状态的AI识别任务允许编辑");
        }
        List<Long> itemIds = bo.getItems().stream()
            .map(AiRecognitionItemUpdateBo::getItemId)
            .distinct()
            .toList();
        List<AiRecognitionItem> oldItems = aiRecognitionItemMapper.selectList(QueryBuilder.lambda(AiRecognitionItem.class)
            .eqIfText(AiRecognitionItem::getTenantId, task.getTenantId())
            .eqIfPresent(AiRecognitionItem::getTaskId, task.getTaskId())
            .inIfNotEmpty(AiRecognitionItem::getItemId, itemIds)
            .build());
        if (oldItems.size() != itemIds.size()) {
            throw new ServiceException("存在不属于当前任务的AI识别明细");
        }
        Map<Long, AiRecognitionItem> oldItemMap = oldItems.stream()
            .collect(Collectors.toMap(AiRecognitionItem::getItemId, Function.identity()));
        for (AiRecognitionItemUpdateBo itemBo : bo.getItems()) {
            AiRecognitionItem oldItem = oldItemMap.get(itemBo.getItemId());
            if (!ITEM_CONFIRM_STATUS_WAIT.equals(oldItem.getConfirmStatus())) {
                throw new ServiceException("已确认的AI识别明细不能编辑");
            }
            validUpdateItem(itemBo);
            AiRecognitionItem update = new AiRecognitionItem();
            update.setItemId(itemBo.getItemId());
            update.setGoodsName(itemBo.getGoodsName());
            update.setStyleNo(itemBo.getStyleNo());
            update.setColorName(itemBo.getColorName());
            update.setSizeName(itemBo.getSizeName());
            update.setQty(itemBo.getQty());
            update.setCostPrice(defaultPrice(itemBo.getCostPrice()));
            update.setSalePrice(defaultPrice(itemBo.getSalePrice()));
            update.setTagPrice(defaultPrice(itemBo.getTagPrice()));
            update.setRemark(itemBo.getRemark());
            update.setManualEdited(MANUAL_EDITED_YES);
            aiRecognitionItemMapper.updateById(update);
        }
        return aiRecognitionItemMapper.selectVoList(QueryBuilder.lambda(AiRecognitionItem.class)
            .eqIfText(AiRecognitionItem::getTenantId, task.getTenantId())
            .eqIfPresent(AiRecognitionItem::getTaskId, task.getTaskId())
            .orderByAsc(AiRecognitionItem::getCreateTime)
            .build());
    }

    private void validEntityBeforeSave(AiRecognitionItem entity) {
        // 可在此扩展通用业务校验
    }

    private void validUpdateItem(AiRecognitionItemUpdateBo itemBo) {
        if (itemBo.getQty() == null || itemBo.getQty() <= 0) {
            throw new ServiceException("数量必须大于0");
        }
        if (isNegative(itemBo.getCostPrice()) || isNegative(itemBo.getSalePrice()) || isNegative(itemBo.getTagPrice())) {
            throw new ServiceException("价格不能小于0");
        }
    }

    private boolean isNegative(BigDecimal value) {
        return value != null && value.compareTo(BigDecimal.ZERO) < 0;
    }

    private BigDecimal defaultPrice(BigDecimal value) {
        return value == null ? BigDecimal.ZERO : value;
    }

    @Override
    public Boolean deleteWithValidByIds(Collection<Long> ids, Boolean isValid) {
        if (isValid) {
            // 可在此扩展删除前业务校验
        }
        return aiRecognitionItemMapper.deleteByIds(ids) > 0;
    }

}
