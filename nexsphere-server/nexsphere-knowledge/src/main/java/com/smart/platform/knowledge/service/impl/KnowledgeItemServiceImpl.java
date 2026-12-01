/**
 * @module 知识宝库模块
 * @fileName KnowledgeItemServiceImpl
 * @desc 知识条目业务逻辑实现
 * @author Smart Platform Team
 * @createTime 2026-06-25
 */
package com.smart.platform.knowledge.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.StringUtils;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.smart.platform.knowledge.domain.entity.KnowledgeItem;
import com.smart.platform.knowledge.dto.KnowledgeItemDTO;
import com.smart.platform.knowledge.dto.KnowledgeQueryDTO;
import com.smart.platform.knowledge.mapper.KnowledgeItemMapper;
import com.smart.platform.knowledge.service.KnowledgeItemService;
import com.smart.platform.system.exception.BusinessException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 知识条目 Service 实现
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class KnowledgeItemServiceImpl extends ServiceImpl<KnowledgeItemMapper, KnowledgeItem> implements KnowledgeItemService {

    /** 错误码段：知识宝库 4100-4199 */
    private static final int ERR_ITEM_NOT_FOUND = 4103;
    private static final int ERR_CATEGORY_NOT_FOUND = 4101;

    private final com.smart.platform.knowledge.mapper.KnowledgeCategoryMapper categoryMapper;

    @Override
    public List<KnowledgeItem> listByQuery(KnowledgeQueryDTO query) {
        LambdaQueryWrapper<KnowledgeItem> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(query.getCategoryId() != null, KnowledgeItem::getCategoryId, query.getCategoryId())
                .eq(StringUtils.isNotBlank(query.getItemType()), KnowledgeItem::getItemType, query.getItemType())
                .eq(query.getStatus() != null, KnowledgeItem::getStatus, query.getStatus())
                .eq(query.getIsFavorite() != null, KnowledgeItem::getIsFavorite, query.getIsFavorite())
                .eq(query.getFavoriteCategoryId() != null, KnowledgeItem::getFavoriteCategoryId, query.getFavoriteCategoryId())
                .and(StringUtils.isNotBlank(query.getKeyword()), w -> w
                        .like(KnowledgeItem::getTitle, query.getKeyword())
                        .or()
                        .like(KnowledgeItem::getContent, query.getKeyword()))
                .orderByDesc(KnowledgeItem::getIsPinned)
                .orderByDesc(KnowledgeItem::getCreateTime);
        return list(wrapper);
    }

    @Override
    public Long saveItem(KnowledgeItemDTO dto) {
        if (dto.getCategoryId() != null) {
            validateCategory(dto.getCategoryId());
        }
        KnowledgeItem item = new KnowledgeItem();
        BeanUtils.copyProperties(dto, item);
        if (item.getStatus() == null) {
            item.setStatus(1);
        }
        if (item.getIsFavorite() == null) {
            item.setIsFavorite(0);
        }
        if (item.getIsPinned() == null) {
            item.setIsPinned(0);
        }
        if (item.getNoteCount() == null) {
            item.setNoteCount(0);
        }
        save(item);
        return item.getId();
    }

    @Override
    public void updateItem(KnowledgeItemDTO dto) {
        if (dto.getId() == null) {
            throw new BusinessException(400, "条目ID不能为空");
        }
        KnowledgeItem item = getById(dto.getId());
        if (item == null) {
            throw new BusinessException(ERR_ITEM_NOT_FOUND, "知识条目不存在");
        }
        if (dto.getCategoryId() != null) {
            validateCategory(dto.getCategoryId());
        }
        BeanUtils.copyProperties(dto, item);
        updateById(item);
    }

    @Override
    public void deleteItem(Long id) {
        KnowledgeItem item = getById(id);
        if (item == null) {
            throw new BusinessException(ERR_ITEM_NOT_FOUND, "知识条目不存在");
        }
        removeById(id);
    }

    @Override
    public void toggleFavorite(Long id, Integer isFavorite, Long favoriteCategoryId) {
        KnowledgeItem item = getById(id);
        if (item == null) {
            throw new BusinessException(ERR_ITEM_NOT_FOUND, "知识条目不存在");
        }
        item.setIsFavorite(isFavorite);
        if (isFavorite == 1 && favoriteCategoryId != null) {
            item.setFavoriteCategoryId(favoriteCategoryId);
        } else if (isFavorite == 0) {
            item.setFavoriteCategoryId(null);
        }
        updateById(item);
    }

    @Override
    public void togglePin(Long id, Integer isPinned) {
        KnowledgeItem item = getById(id);
        if (item == null) {
            throw new BusinessException(ERR_ITEM_NOT_FOUND, "知识条目不存在");
        }
        item.setIsPinned(isPinned);
        updateById(item);
    }

    @Override
    public void toggleArchive(Long id, Integer status) {
        KnowledgeItem item = getById(id);
        if (item == null) {
            throw new BusinessException(ERR_ITEM_NOT_FOUND, "知识条目不存在");
        }
        item.setStatus(status);
        updateById(item);
    }

    private void validateCategory(Long categoryId) {
        if (categoryMapper.selectById(categoryId) == null) {
            throw new BusinessException(ERR_CATEGORY_NOT_FOUND, "所属分类不存在");
        }
    }
}
