package org.dromara.xiye.service;

import org.dromara.common.core.domain.PageResult;
import org.dromara.common.mybatis.core.page.PageQuery;
import org.dromara.xiye.domain.bo.LabelTemplateBo;
import org.dromara.xiye.domain.vo.LabelTemplateVo;

import java.util.Collection;
import java.util.List;

/**
 * 西野序标签模板Service接口
 *
 * @author Xiyo
 * @date 2026-06-16
 */
public interface ILabelTemplateService {

    /**
     * 查询西野序标签模板
     *
     * @param templateId 主键
     * @return 西野序标签模板
     */
    LabelTemplateVo queryById(Long templateId);

    /**
     * 分页查询西野序标签模板列表
     *
     * @param bo        查询条件
     * @param pageQuery 分页参数
     * @return 西野序标签模板分页列表
     */
    PageResult<LabelTemplateVo> queryPageList(LabelTemplateBo bo, PageQuery pageQuery);

    /**
     * 查询符合条件的西野序标签模板列表
     *
     * @param bo 查询条件
     * @return 西野序标签模板列表
     */
    List<LabelTemplateVo> queryList(LabelTemplateBo bo);

    /**
     * 新增西野序标签模板
     *
     * @param bo 西野序标签模板
     * @return 是否新增成功
     */
    Boolean insertByBo(LabelTemplateBo bo);

    /**
     * 修改西野序标签模板
     *
     * @param bo 西野序标签模板
     * @return 是否修改成功
     */
    Boolean updateByBo(LabelTemplateBo bo);

    /**
     * 修改西野序标签模板状态
     *
     * @param templateId 主键
     * @param status     状态值
     * @return 是否修改成功
     */
    Boolean updateStatus(Long templateId, String status);

    /**
     * 校验并批量删除西野序标签模板信息
     *
     * @param ids     待删除的主键集合
     * @param isValid 是否进行有效性校验
     * @return 是否删除成功
     */
    Boolean deleteWithValidByIds(Collection<Long> ids, Boolean isValid);

}
