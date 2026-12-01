/**
 * @module 知识宝库模块
 * @fileName KnowledgeFavoriteCategoryServiceImpl
 * @desc 知识收藏分类业务逻辑实现
 * @author Smart Platform Team
 * @createTime 2026-06-25
 */
package com.smart.platform.knowledge.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.smart.platform.knowledge.domain.entity.KnowledgeFavoriteCategory;
import com.smart.platform.knowledge.domain.entity.KnowledgeItem;
import com.smart.platform.knowledge.dto.KnowledgeFavoriteCategoryDTO;
import com.smart.platform.knowledge.mapper.KnowledgeFavoriteCategoryMapper;
import com.smart.platform.knowledge.mapper.KnowledgeItemMapper;
import com.smart.platform.knowledge.service.KnowledgeFavoriteCategoryService;
import com.smart.platform.system.exception.BusinessException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * 知识收藏分类 Service 实现
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class KnowledgeFavoriteCategoryServiceImpl extends ServiceImpl<KnowledgeFavoriteCategoryMapper, KnowledgeFavoriteCategory> implements KnowledgeFavoriteCategoryService {

    /** 错误码段：知识宝库 4100-4199 */
    private static final int ERR_FAV_CATEGORY_NOT_FOUND = 4104;
    private static final int ERR_FAV_CATEGORY_SYSTEM = 4105;
    private static final int ERR_FAV_CATEGORY_HAS_ITEMS = 4106;

    private final KnowledgeItemMapper knowledgeItemMapper;

    @Override
    public List<KnowledgeFavoriteCategory> listAll() {
        LambdaQueryWrapper<KnowledgeFavoriteCategory> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(KnowledgeFavoriteCategory::getDeleted, 0)
                .orderByAsc(KnowledgeFavoriteCategory::getSort)
                .orderByAsc(KnowledgeFavoriteCategory::getCreateTime);
        return list(wrapper);
    }

    @Override
    public void saveCategory(KnowledgeFavoriteCategoryDTO dto) {
        KnowledgeFavoriteCategory category = new KnowledgeFavoriteCategory();
        BeanUtils.copyProperties(dto, category);
        if (category.getSort() == null) {
            category.setSort(0);
        }
        save(category);
    }

    @Override
    public void updateCategory(KnowledgeFavoriteCategoryDTO dto) {
        if (dto.getId() == null) {
            throw new BusinessException(400, "分类ID不能为空");
        }
        // 系统默认分类（全部收藏，id=0）不可编辑
        if (dto.getId() == 0L) {
            throw new BusinessException(ERR_FAV_CATEGORY_SYSTEM, "系统默认分类不可编辑");
        }
        KnowledgeFavoriteCategory category = getById(dto.getId());
        if (category == null) {
            throw new BusinessException(ERR_FAV_CATEGORY_NOT_FOUND, "收藏分类不存在");
        }
        BeanUtils.copyProperties(dto, category);
        updateById(category);
    }

    @Override
    public void deleteCategory(Long id) {
        // 系统默认分类（全部收藏，id=0）不可删除
        if (id == 0L) {
            throw new BusinessException(ERR_FAV_CATEGORY_SYSTEM, "系统默认分类不可删除");
        }
        KnowledgeFavoriteCategory category = getById(id);
        if (category == null) {
            throw new BusinessException(ERR_FAV_CATEGORY_NOT_FOUND, "收藏分类不存在");
        }
        // 校验该收藏分类下是否有关联的知识条目
        long itemCount = knowledgeItemMapper.selectCount(
                new LambdaQueryWrapper<KnowledgeItem>()
                        .eq(KnowledgeItem::getFavoriteCategoryId, id)
        );
        if (itemCount > 0) {
            throw new BusinessException(ERR_FAV_CATEGORY_HAS_ITEMS, "该收藏分类下存在知识条目，不允许删除");
        }
        // 物理删除（绕过 MyBatis-Plus 逻辑删除机制）
        baseMapper.physicalDeleteById(id);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void batchUpdateSort(List<KnowledgeFavoriteCategoryDTO> list) {
        if (list == null || list.isEmpty()) {
            return;
        }
        for (KnowledgeFavoriteCategoryDTO dto : list) {
            if (dto.getId() == null || dto.getSort() == null) {
                continue;
            }
            KnowledgeFavoriteCategory category = new KnowledgeFavoriteCategory();
            category.setId(dto.getId());
            category.setSort(dto.getSort());
            updateById(category);
        }
    }
}
