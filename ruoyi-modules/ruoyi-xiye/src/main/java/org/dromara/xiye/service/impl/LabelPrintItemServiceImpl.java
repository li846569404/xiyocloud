package org.dromara.xiye.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.dromara.common.core.domain.PageResult;
import org.dromara.common.core.utils.MapstructUtils;
import org.dromara.common.mybatis.core.page.PageQuery;
import org.dromara.common.mybatis.core.query.QueryBuilder;
import org.dromara.xiye.domain.LabelPrintItem;
import org.dromara.xiye.domain.bo.LabelPrintItemBo;
import org.dromara.xiye.domain.vo.LabelPrintItemVo;
import org.dromara.xiye.mapper.LabelPrintItemMapper;
import org.dromara.xiye.service.ILabelPrintItemService;
import org.springframework.stereotype.Service;

import java.util.Collection;
import java.util.List;

/**
 * 西野序标签打印明细Service业务层处理
 *
 * @author Xiyo
 * @date 2026-06-16
 */
@Slf4j
@RequiredArgsConstructor
@Service
public class LabelPrintItemServiceImpl implements ILabelPrintItemService {

    private final LabelPrintItemMapper labelPrintItemMapper;

    @Override
    public LabelPrintItemVo queryById(Long itemId) {
        return labelPrintItemMapper.selectVoById(itemId);
    }

    @Override
    public PageResult<LabelPrintItemVo> queryPageList(LabelPrintItemBo bo, PageQuery pageQuery) {
        LambdaQueryWrapper<LabelPrintItem> lqw = buildQueryWrapper(bo);
        Page<LabelPrintItemVo> result = labelPrintItemMapper.selectVoPage(pageQuery.build(), lqw);
        return PageResult.build(result.getRecords(), result.getTotal());
    }

    @Override
    public List<LabelPrintItemVo> queryList(LabelPrintItemBo bo) {
        LambdaQueryWrapper<LabelPrintItem> lqw = buildQueryWrapper(bo);
        return labelPrintItemMapper.selectVoList(lqw);
    }

    private LambdaQueryWrapper<LabelPrintItem> buildQueryWrapper(LabelPrintItemBo bo) {
        return QueryBuilder.lambda(LabelPrintItem.class)
            .eqIfText(LabelPrintItem::getTenantId, bo.getTenantId())
            .eqIfPresent(LabelPrintItem::getTaskId, bo.getTaskId())
            .eqIfPresent(LabelPrintItem::getSkuId, bo.getSkuId())
            .eqIfText(LabelPrintItem::getBarcode, bo.getBarcode())
            .eqIfPresent(LabelPrintItem::getPrintQty, bo.getPrintQty())
            .eqIfPresent(LabelPrintItem::getPrintedQty, bo.getPrintedQty())
            .eqIfText(LabelPrintItem::getLabelSnapshot, bo.getLabelSnapshot())
            .orderByDesc(LabelPrintItem::getCreateTime)
            .build();
    }

    @Override
    public Boolean insertByBo(LabelPrintItemBo bo) {
        LabelPrintItem add = MapstructUtils.convert(bo, LabelPrintItem.class);
        validEntityBeforeSave(add);
        boolean flag = labelPrintItemMapper.insert(add) > 0;
        if (flag) {
            bo.setItemId(add.getItemId());
        }
        return flag;
    }

    @Override
    public Boolean updateByBo(LabelPrintItemBo bo) {
        LabelPrintItem update = MapstructUtils.convert(bo, LabelPrintItem.class);
        validEntityBeforeSave(update);
        return labelPrintItemMapper.updateById(update) > 0;
    }

    private void validEntityBeforeSave(LabelPrintItem entity) {
        // 可在此扩展通用业务校验
    }

    @Override
    public Boolean deleteWithValidByIds(Collection<Long> ids, Boolean isValid) {
        if (isValid) {
            // 可在此扩展删除前业务校验
        }
        return labelPrintItemMapper.deleteByIds(ids) > 0;
    }

}
