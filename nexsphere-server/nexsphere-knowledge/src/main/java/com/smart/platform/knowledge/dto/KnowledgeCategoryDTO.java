/**
 * @module 知识宝库模块
 * @fileName KnowledgeCategoryDTO
 * @desc 知识分类数据传输对象
 * @author Smart Platform Team
 * @createTime 2026-06-25
 */
package com.smart.platform.knowledge.dto;

import lombok.Data;

import java.io.Serializable;

/**
 * 知识分类 DTO
 */
@Data
public class KnowledgeCategoryDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long id;
    private String categoryName;
    private String categoryCode;
    private Long parentId;
    private String themeTint;
    private Integer sort;
    private String icon;
    private String description;
}
