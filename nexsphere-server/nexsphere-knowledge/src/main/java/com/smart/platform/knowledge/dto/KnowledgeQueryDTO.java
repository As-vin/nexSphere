/**
 * @module 知识宝库模块
 * @fileName KnowledgeQueryDTO
 * @desc 知识条目查询条件
 * @author Smart Platform Team
 * @createTime 2026-06-25
 */
package com.smart.platform.knowledge.dto;

import lombok.Data;

import java.io.Serializable;

/**
 * 知识条目查询 DTO
 */
@Data
public class KnowledgeQueryDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 分类 ID
     */
    private Long categoryId;

    /**
     * 搜索关键词（标题/内容）
     */
    private String keyword;

    /**
     * 条目类型
     */
    private String itemType;

    /**
     * 状态（0-归档, 1-正常）
     */
    private Integer status;

    /**
     * 是否收藏
     */
    private Integer isFavorite;

    /**
     * 收藏分类 ID
     */
    private Long favoriteCategoryId;
}
