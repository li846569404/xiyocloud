package org.dromara.xiye.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.dromara.common.core.domain.PageResult;
import org.dromara.common.core.utils.MapstructUtils;
import org.dromara.common.mybatis.core.page.PageQuery;
import org.dromara.common.mybatis.core.query.QueryBuilder;
import org.dromara.xiye.domain.LabelTemplate;
import org.dromara.xiye.domain.bo.LabelTemplateBo;
import org.dromara.xiye.domain.vo.LabelTemplateVo;
import org.dromara.xiye.mapper.LabelTemplateMapper;
import org.dromara.xiye.service.ILabelTemplateService;
import org.springframework.stereotype.Service;

import java.util.Collection;
import java.util.List;

/**
 * 西野序标签模板Service业务层处理
 *
 * @author Xiyo
 * @date 2026-06-16
 */
@Slf4j
@RequiredArgsConstructor
@Service
public class LabelTemplateServiceImpl implements ILabelTemplateService {

    private final LabelTemplateMapper labelTemplateMapper;

    /**
     * 查询西野序标签模板
     *
     * @param templateId 主键
     * @return 西野序标签模板
     */
    @Override
    public LabelTemplateVo queryById(Long templateId) {
        return labelTemplateMapper.selectVoById(templateId);
    }

    /**
     * 分页查询西野序标签模板列表
     *
     * @param bo        查询条件
     * @param pageQuery 分页参数
     * @return 西野序标签模板分页列表
     */
    @Override
    public PageResult<LabelTemplateVo> queryPageList(LabelTemplateBo bo, PageQuery pageQuery) {
        LambdaQueryWrapper<LabelTemplate> lqw = buildQueryWrapper(bo);
        Page<LabelTemplateVo> result = labelTemplateMapper.selectVoPage(pageQuery.build(), lqw);
        return PageResult.build(result.getRecords(), result.getTotal());
    }

    /**
     * 查询符合条件的西野序标签模板列表
     *
     * @param bo 查询条件
     * @return 西野序标签模板列表
     */
    @Override
    public List<LabelTemplateVo> queryList(LabelTemplateBo bo) {
        LambdaQueryWrapper<LabelTemplate> lqw = buildQueryWrapper(bo);
        return labelTemplateMapper.selectVoList(lqw);
    }

    private LambdaQueryWrapper<LabelTemplate> buildQueryWrapper(LabelTemplateBo bo) {
        return QueryBuilder.lambda(LabelTemplate.class)
            .eqIfText(LabelTemplate::getTenantId, bo.getTenantId())
            .likeIfText(LabelTemplate::getTemplateName, bo.getTemplateName())
            .eqIfPresent(LabelTemplate::getWidthMm, bo.getWidthMm())
            .eqIfPresent(LabelTemplate::getHeightMm, bo.getHeightMm())
            .eqIfText(LabelTemplate::getIsDefault, bo.getIsDefault())
            .eqIfText(LabelTemplate::getStatus, bo.getStatus())
            .orderByDesc(LabelTemplate::getCreateTime)
            .build();
    }

    /**
     * 新增西野序标签模板
     *
     * @param bo 西野序标签模板
     * @return 是否新增成功
     */
    @Override
    public Boolean insertByBo(LabelTemplateBo bo) {
        LabelTemplate add = MapstructUtils.convert(bo, LabelTemplate.class);
        validEntityBeforeSave(add);
        boolean flag = labelTemplateMapper.insert(add) > 0;
        if (flag) {
            bo.setTemplateId(add.getTemplateId());
        }
        return flag;
    }

    /**
     * 修改西野序标签模板
     *
     * @param bo 西野序标签模板
     * @return 是否修改成功
     */
    @Override
    public Boolean updateByBo(LabelTemplateBo bo) {
        LabelTemplate update = MapstructUtils.convert(bo, LabelTemplate.class);
        validEntityBeforeSave(update);
        return labelTemplateMapper.updateById(update) > 0;
    }

    /**
     * 修改西野序标签模板状态
     *
     * @param templateId 主键
     * @param status     状态值
     * @return 是否修改成功
     */
    @Override
    public Boolean updateStatus(Long templateId, String status) {
        return labelTemplateMapper.lambda()
            .set(LabelTemplate::getStatus, status)
            .eq(LabelTemplate::getTemplateId, templateId)
            .update();
    }

    /**
     * 保存前的数据校验
     */
    private void validEntityBeforeSave(LabelTemplate entity) {
        // 可在此扩展通用业务校验
    }

    /**
     * 校验并批量删除西野序标签模板信息
     *
     * @param ids     待删除的主键集合
     * @param isValid 是否进行有效性校验
     * @return 是否删除成功
     */
    @Override
    public Boolean deleteWithValidByIds(Collection<Long> ids, Boolean isValid) {
        if (isValid) {
            // 可在此扩展删除前业务校验
        }
        return labelTemplateMapper.deleteByIds(ids) > 0;
    }

}
