/**
 * @module 知识宝库模块
 * @fileName KnowledgeItemDTO
 * @desc 知识条目数据传输对象
 * @author Smart Platform Team
 * @createTime 2026-06-25
 */
package com.smart.platform.knowledge.dto;

import lombok.Data;

import java.io.Serializable;

/**
 * 知识条目 DTO
 */
@Data
public class KnowledgeItemDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long id;
    private Long categoryId;
    private String title;
    private String content;
    private String itemType;
    private String fileUrl;
    private String thumbnailUrl;
    private Long coverId;
    private String tags;
    private Integer isFavorite;
    private Long favoriteCategoryId;
    private Integer isPinned;
    private Integer noteCount;
    private Integer status;
}
