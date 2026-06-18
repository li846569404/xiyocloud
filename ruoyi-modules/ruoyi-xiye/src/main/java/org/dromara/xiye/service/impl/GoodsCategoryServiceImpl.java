package org.dromara.xiye.service.impl;

import cn.hutool.core.util.ObjectUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.dromara.common.core.exception.ServiceException;
import org.dromara.common.core.utils.MapstructUtils;
import org.dromara.common.core.utils.StringUtils;
import org.dromara.common.mybatis.core.query.QueryBuilder;
import org.dromara.xiye.domain.GoodsCategory;
import org.dromara.xiye.domain.bo.GoodsCategoryBo;
import org.dromara.xiye.domain.vo.GoodsCategoryVo;
import org.dromara.xiye.mapper.GoodsCategoryMapper;
import org.dromara.xiye.service.IGoodsCategoryService;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

/**
 * 西野序商品分类Service业务层处理
 *
 * @author Xiyo
 * @date 2026-06-16
 */
@Slf4j
@RequiredArgsConstructor
@Service
public class GoodsCategoryServiceImpl implements IGoodsCategoryService {

    private final GoodsCategoryMapper goodsCategoryMapper;

    /**
     * 查询西野序商品分类
     *
     * @param categoryId 主键
     * @return 西野序商品分类
     */
    @Override
    public GoodsCategoryVo queryById(Long categoryId) {
        return goodsCategoryMapper.selectVoById(categoryId);
    }

    /**
     * 查询符合条件的西野序商品分类列表
     *
     * @param bo 查询条件
     * @return 西野序商品分类列表
     */
    @Override
    public List<GoodsCategoryVo> queryList(GoodsCategoryBo bo) {
        LambdaQueryWrapper<GoodsCategory> lqw = buildQueryWrapper(bo);
        return goodsCategoryMapper.selectVoList(lqw);
    }

    private LambdaQueryWrapper<GoodsCategory> buildQueryWrapper(GoodsCategoryBo bo) {
        return QueryBuilder.lambda(GoodsCategory.class)
            .eqIfText(GoodsCategory::getTenantId, bo.getTenantId())
            .eqIfPresent(GoodsCategory::getParentId, bo.getParentId())
            .eqIfText(GoodsCategory::getAncestors, bo.getAncestors())
            .likeIfText(GoodsCategory::getCategoryName, bo.getCategoryName())
            .eqIfPresent(GoodsCategory::getOrderNum, bo.getOrderNum())
            .eqIfText(GoodsCategory::getStatus, bo.getStatus())
            .orderByAsc(GoodsCategory::getAncestors)
            .orderByAsc(GoodsCategory::getParentId)
            .orderByAsc(GoodsCategory::getOrderNum)
            .orderByAsc(GoodsCategory::getCategoryId)
            .build();
    }

    /**
     * 新增西野序商品分类
     *
     * @param bo 西野序商品分类
     * @return 是否新增成功
     */
    @Override
    public Boolean insertByBo(GoodsCategoryBo bo) {
        GoodsCategory add = MapstructUtils.convert(bo, GoodsCategory.class);
        fillTreeMetaBeforeSave(add, false);
        validEntityBeforeSave(add);
        boolean flag = goodsCategoryMapper.insert(add) > 0;
        if (flag) {
            bo.setCategoryId(add.getCategoryId());
        }
        return flag;
    }

    /**
     * 修改西野序商品分类
     *
     * @param bo 西野序商品分类
     * @return 是否修改成功
     */
    @Override
    public Boolean updateByBo(GoodsCategoryBo bo) {
        GoodsCategory update = MapstructUtils.convert(bo, GoodsCategory.class);
        fillTreeMetaBeforeSave(update, true);
        validEntityBeforeSave(update);
        return goodsCategoryMapper.updateById(update) > 0;
    }

    /**
     * 修改西野序商品分类状态
     *
     * @param categoryId 主键
     * @param status     状态值
     * @return 是否修改成功
     */
    @Override
    public Boolean updateStatus(Long categoryId, String status) {
        return goodsCategoryMapper.lambda()
            .set(GoodsCategory::getStatus, status)
            .eq(GoodsCategory::getCategoryId, categoryId)
            .update();
    }

    /**
     * 调整西野序商品分类排序
     *
     * @param categoryId 主键
     * @param sortValue  排序值
     * @return 是否修改成功
     */
    @Override
    public Boolean updateSort(Long categoryId, Integer sortValue) {
        return goodsCategoryMapper.lambda()
            .set(GoodsCategory::getOrderNum, sortValue)
            .eq(GoodsCategory::getCategoryId, categoryId)
            .update();
    }

    /**
     * 保存前的数据校验
     */
    private void validEntityBeforeSave(GoodsCategory entity) {
        // 可在此扩展通用业务校验
    }

    private void fillTreeMetaBeforeSave(GoodsCategory entity, boolean updateMode) {
        if (entity.getParentId() == null) {
            entity.setParentId(0L);
        }
        if (ObjectUtil.equal(entity.getCategoryId(), entity.getParentId())) {
            throw new ServiceException("西野序商品分类父节点不能选择自身");
        }
        GoodsCategory parent = null;
        if (!ObjectUtil.equal(entity.getParentId(), 0L)) {
            parent = goodsCategoryMapper.selectById(entity.getParentId());
            if (ObjectUtil.isNull(parent)) {
                throw new ServiceException("西野序商品分类父节点不存在");
            }
        }
        if (updateMode && entity.getCategoryId() != null && ObjectUtil.isNotNull(parent)
            && containsAncestor(parent.getAncestors(), entity.getCategoryId())) {
            throw new ServiceException("不能选择当前节点或其子节点作为父节点");
        }
        String newAncestors = resolveAncestors(entity.getParentId(), parent);
        if (updateMode && entity.getCategoryId() != null) {
            GoodsCategory oldEntity = goodsCategoryMapper.selectById(entity.getCategoryId());
            if (ObjectUtil.isNull(oldEntity)) {
                throw new ServiceException("西野序商品分类不存在，无法修改");
            }
            String oldAncestors = oldEntity.getAncestors();
            entity.setAncestors(newAncestors);
            if (!StringUtils.equals(oldAncestors, newAncestors)) {
                updateChildrenAncestors(entity.getCategoryId(), newAncestors, oldAncestors);
            }
        } else {
            entity.setAncestors(newAncestors);
        }
    }

    private String resolveAncestors(Long parentId, GoodsCategory parent) {
        if (ObjectUtil.equal(parentId, 0L)) {
            return "0";
        }
        String parentAncestors = parent.getAncestors();
        if (StringUtils.isBlank(parentAncestors)) {
            return String.valueOf(parentId);
        }
        return parentAncestors + StringUtils.SEPARATOR + parentId;
    }

    private void updateChildrenAncestors(Long currentId, String newAncestors, String oldAncestors) {
        List<GoodsCategory> children = goodsCategoryMapper.lambda()
            .select(GoodsCategory::getCategoryId, GoodsCategory::getAncestors)
            .findInSet(currentId, GoodsCategory::getAncestors)
            .list();
        List<GoodsCategory> updateList = new ArrayList<>();
        for (GoodsCategory child : children) {
            String ancestors = child.getAncestors();
            if (StringUtils.isBlank(ancestors)) {
                continue;
            }
            GoodsCategory update = new GoodsCategory();
            update.setCategoryId(child.getCategoryId());
            update.setAncestors(StringUtils.replaceOnce(ancestors, oldAncestors, newAncestors));
            updateList.add(update);
        }
        if (!updateList.isEmpty()) {
            goodsCategoryMapper.updateBatchById(updateList);
        }
    }

    private boolean containsAncestor(String ancestors, Long nodeId) {
        for (String item : StringUtils.splitList(ancestors)) {
            if (StringUtils.equals(item, String.valueOf(nodeId))) {
                return true;
            }
        }
        return false;
    }

    /**
     * 校验并批量删除西野序商品分类信息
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
        return goodsCategoryMapper.deleteByIds(ids) > 0;
    }

}
