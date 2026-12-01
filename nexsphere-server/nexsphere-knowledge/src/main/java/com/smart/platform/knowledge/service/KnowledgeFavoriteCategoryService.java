/**
 * @module 知识宝库模块
 * @fileName KnowledgeFavoriteCategoryService
 * @desc 知识收藏分类业务逻辑接口
 * @author Smart Platform Team
 * @createTime 2026-06-25
 */
package com.smart.platform.knowledge.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.smart.platform.knowledge.domain.entity.KnowledgeFavoriteCategory;
import com.smart.platform.knowledge.dto.KnowledgeFavoriteCategoryDTO;

import java.util.List;

/**
 * 知识收藏分类 Service 接口
 */
public interface KnowledgeFavoriteCategoryService extends IService<KnowledgeFavoriteCategory> {

    /**
     * 查询全部分类（按 sort 升序）
     *
     * @return 收藏分类列表
     */
    List<KnowledgeFavoriteCategory> listAll();

    /**
     * 保存分类
     *
     * @param dto 分类信息
     */
    void saveCategory(KnowledgeFavoriteCategoryDTO dto);

    /**
     * 更新分类
     *
     * @param dto 分类信息
     */
    void updateCategory(KnowledgeFavoriteCategoryDTO dto);

    /**
     * 删除分类（逻辑删除）
     *
     * @param id 分类ID
     */
    void deleteCategory(Long id);

    /**
     * 批量更新收藏分类排序
     *
     * @param list 分类排序列表（id + sort）
     */
    void batchUpdateSort(List<KnowledgeFavoriteCategoryDTO> list);
}
