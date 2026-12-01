/**
 * @module 知识宝库模块
 * @fileName KnowledgeCategoryService
 * @desc 知识分类业务逻辑接口
 * @author Smart Platform Team
 * @createTime 2026-06-25
 */
package com.smart.platform.knowledge.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.smart.platform.knowledge.domain.entity.KnowledgeCategory;
import com.smart.platform.knowledge.dto.KnowledgeCategoryDTO;

import java.util.List;

/**
 * 知识分类 Service 接口
 */
public interface KnowledgeCategoryService extends IService<KnowledgeCategory> {

    /**
     * 查询全部分类（按 sort 排序）
     *
     * @return 分类列表
     */
    List<KnowledgeCategory> listAll();

    /**
     * 查询树形分类结构
     *
     * @return 树形分类列表
     */
    List<KnowledgeCategory> listTree();

    /**
     * 查询指定父分类下的直接子分类
     *
     * @param parentId 父分类ID（null表示顶级）
     * @return 子分类列表
     */
    List<KnowledgeCategory> listChildren(Long parentId);

    /**
     * 保存分类
     *
     * @param dto 分类信息
     */
    void saveCategory(KnowledgeCategoryDTO dto);

    /**
     * 更新分类
     *
     * @param dto 分类信息
     */
    void updateCategory(KnowledgeCategoryDTO dto);

    /**
     * 删除分类（逻辑删除）
     *
     * @param id 分类 ID
     */
    void deleteCategory(Long id);

    /**
     * 批量更新分类排序
     *
     * @param list 分类排序列表（id + sort）
     */
    void batchUpdateSort(List<KnowledgeCategoryDTO> list);
}
