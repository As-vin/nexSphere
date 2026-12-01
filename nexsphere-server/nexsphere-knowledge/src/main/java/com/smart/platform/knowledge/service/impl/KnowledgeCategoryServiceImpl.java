/**
 * @module 知识宝库模块
 * @fileName KnowledgeCategoryServiceImpl
 * @desc 知识分类业务逻辑实现
 * @author Smart Platform Team
 * @createTime 2026-06-25
 */
package com.smart.platform.knowledge.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.smart.platform.knowledge.domain.entity.KnowledgeCategory;
import com.smart.platform.knowledge.domain.entity.KnowledgeItem;
import com.smart.platform.knowledge.dto.KnowledgeCategoryDTO;
import com.smart.platform.knowledge.mapper.KnowledgeCategoryMapper;
import com.smart.platform.knowledge.mapper.KnowledgeItemMapper;
import com.smart.platform.knowledge.service.KnowledgeCategoryService;
import com.smart.platform.system.exception.BusinessException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 知识分类 Service 实现
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class KnowledgeCategoryServiceImpl extends ServiceImpl<KnowledgeCategoryMapper, KnowledgeCategory> implements KnowledgeCategoryService {

    /** 错误码段：知识宝库 4100-4199 */
    private static final int ERR_CATEGORY_NOT_FOUND = 4101;
    private static final int ERR_CATEGORY_CODE_DUPLICATE = 4102;
    private static final int ERR_CATEGORY_HAS_ITEMS = 4107;

    private final KnowledgeItemMapper knowledgeItemMapper;

    @Override
    public List<KnowledgeCategory> listAll() {
        LambdaQueryWrapper<KnowledgeCategory> wrapper = new LambdaQueryWrapper<>();
        wrapper.orderByAsc(KnowledgeCategory::getSort)
                .orderByAsc(KnowledgeCategory::getCreateTime);
        return list(wrapper);
    }

    @Override
    public List<KnowledgeCategory> listTree() {
        List<KnowledgeCategory> all = listAll();
        return buildTree(all, null);
    }

    @Override
    public List<KnowledgeCategory> listChildren(Long parentId) {
        LambdaQueryWrapper<KnowledgeCategory> wrapper = new LambdaQueryWrapper<>();
        if (parentId == null) {
            wrapper.isNull(KnowledgeCategory::getParentId);
        } else {
            wrapper.eq(KnowledgeCategory::getParentId, parentId);
        }
        wrapper.orderByAsc(KnowledgeCategory::getSort)
                .orderByAsc(KnowledgeCategory::getCreateTime);
        return list(wrapper);
    }

    private List<KnowledgeCategory> buildTree(List<KnowledgeCategory> all, Long parentId) {
        Map<Long, List<KnowledgeCategory>> childrenMap = all.stream()
                .collect(Collectors.groupingBy(c -> c.getParentId() != null ? c.getParentId() : -1L));
        List<KnowledgeCategory> roots = all.stream()
                .filter(c -> (parentId == null && c.getParentId() == null)
                        || (parentId != null && parentId.equals(c.getParentId())))
                .collect(Collectors.toList());
        for (KnowledgeCategory root : roots) {
            List<KnowledgeCategory> children = childrenMap.getOrDefault(root.getId(), new ArrayList<>());
            for (KnowledgeCategory child : children) {
                child.setChildren(buildTree(all, child.getId()));
            }
            root.setChildren(children);
        }
        return roots;
    }

    @Override
    public void saveCategory(KnowledgeCategoryDTO dto) {
        KnowledgeCategory exist = baseMapper.selectByCode(dto.getCategoryCode());
        if (exist != null) {
            throw new BusinessException(ERR_CATEGORY_CODE_DUPLICATE, "分类编码已存在");
        }
        KnowledgeCategory category = new KnowledgeCategory();
        BeanUtils.copyProperties(dto, category);
        if (category.getSort() == null) {
            category.setSort(0);
        }
        save(category);
    }

    @Override
    public void updateCategory(KnowledgeCategoryDTO dto) {
        if (dto.getId() == null) {
            throw new BusinessException(400, "分类ID不能为空");
        }
        KnowledgeCategory category = getById(dto.getId());
        if (category == null) {
            throw new BusinessException(ERR_CATEGORY_NOT_FOUND, "分类不存在");
        }
        if (!category.getCategoryCode().equals(dto.getCategoryCode())) {
            KnowledgeCategory exist = baseMapper.selectByCode(dto.getCategoryCode());
            if (exist != null && !exist.getId().equals(dto.getId())) {
                throw new BusinessException(ERR_CATEGORY_CODE_DUPLICATE, "分类编码已存在");
            }
        }
        BeanUtils.copyProperties(dto, category);
        updateById(category);
    }

    @Override
    public void deleteCategory(Long id) {
        KnowledgeCategory category = getById(id);
        if (category == null) {
            throw new BusinessException(ERR_CATEGORY_NOT_FOUND, "分类不存在");
        }
        // 收集该分类及其所有子分类的 ID
        List<Long> allCategoryIds = collectAllChildIds(id);
        // 校验这些分类下是否有关联的知识条目
        long itemCount = knowledgeItemMapper.selectCount(
                new LambdaQueryWrapper<KnowledgeItem>()
                        .in(KnowledgeItem::getCategoryId, allCategoryIds)
        );
        if (itemCount > 0) {
            throw new BusinessException(ERR_CATEGORY_HAS_ITEMS, "该目录分类或其子分类下存在知识条目，不允许删除");
        }
        // 物理删除该分类及所有子分类（绕过 MyBatis-Plus 逻辑删除机制）
        if (allCategoryIds.size() == 1) {
            baseMapper.physicalDeleteById(id);
        } else {
            baseMapper.physicalDeleteBatchIds(allCategoryIds);
        }
    }

    /**
     * 递归收集指定分类及其所有后代子分类的 ID 列表
     *
     * @param parentId 父分类 ID
     * @return 包含自身及所有子分类的 ID 列表
     */
    private List<Long> collectAllChildIds(Long parentId) {
        List<Long> ids = new ArrayList<>();
        ids.add(parentId);
        LambdaQueryWrapper<KnowledgeCategory> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(KnowledgeCategory::getParentId, parentId);
        List<KnowledgeCategory> children = list(wrapper);
        for (KnowledgeCategory child : children) {
            ids.addAll(collectAllChildIds(child.getId()));
        }
        return ids;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void batchUpdateSort(List<KnowledgeCategoryDTO> list) {
        if (list == null || list.isEmpty()) {
            return;
        }
        for (KnowledgeCategoryDTO dto : list) {
            if (dto.getId() == null || dto.getSort() == null) {
                continue;
            }
            KnowledgeCategory category = new KnowledgeCategory();
            category.setId(dto.getId());
            category.setSort(dto.getSort());
            updateById(category);
        }
    }
}
