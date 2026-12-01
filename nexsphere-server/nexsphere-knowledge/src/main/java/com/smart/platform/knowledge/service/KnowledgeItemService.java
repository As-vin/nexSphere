/**
 * @module 知识宝库模块
 * @fileName KnowledgeItemService
 * @desc 知识条目业务逻辑接口
 * @author Smart Platform Team
 * @createTime 2026-06-25
 */
package com.smart.platform.knowledge.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.smart.platform.knowledge.domain.entity.KnowledgeItem;
import com.smart.platform.knowledge.dto.KnowledgeItemDTO;
import com.smart.platform.knowledge.dto.KnowledgeQueryDTO;

import java.util.List;

/**
 * 知识条目 Service 接口
 */
public interface KnowledgeItemService extends IService<KnowledgeItem> {

    /**
     * 按条件查询条目列表
     *
     * @param query 查询条件
     * @return 条目列表
     */
    List<KnowledgeItem> listByQuery(KnowledgeQueryDTO query);

    /**
     * 保存条目
     *
     * @param dto 条目信息
     * @return 创建的条目 ID
     */
    Long saveItem(KnowledgeItemDTO dto);

    /**
     * 更新条目
     *
     * @param dto 条目信息
     */
    void updateItem(KnowledgeItemDTO dto);

    /**
     * 删除条目（逻辑删除）
     *
     * @param id 条目 ID
     */
    void deleteItem(Long id);

    /**
     * 切换收藏状态
     *
     * @param id 条目 ID
     * @param isFavorite 是否收藏
     * @param favoriteCategoryId 收藏分类ID
     */
    void toggleFavorite(Long id, Integer isFavorite, Long favoriteCategoryId);

    /**
     * 切换置顶状态
     *
     * @param id 条目 ID
     * @param isPinned 是否置顶
     */
    void togglePin(Long id, Integer isPinned);

    /**
     * 归档/还原条目
     *
     * @param id 条目 ID
     * @param status 状态（0-归档, 1-正常）
     */
    void toggleArchive(Long id, Integer status);
}
