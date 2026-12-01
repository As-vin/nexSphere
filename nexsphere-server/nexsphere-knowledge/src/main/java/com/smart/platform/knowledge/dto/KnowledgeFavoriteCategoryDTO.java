/**
 * @module 知识宝库模块
 * @fileName KnowledgeFavoriteCategoryDTO
 * @desc 知识收藏分类数据传输对象
 * @author Smart Platform Team
 * @createTime 2026-06-25
 */
package com.smart.platform.knowledge.dto;

import lombok.Data;

/**
 * 知识收藏分类 DTO
 */
@Data
public class KnowledgeFavoriteCategoryDTO {

    /**
     * 分类ID
     */
    private Long id;

    /**
     * 分类名称
     */
    private String categoryName;

    /**
     * 排序权重（越小越靠前）
     */
    private Integer sort;
}
