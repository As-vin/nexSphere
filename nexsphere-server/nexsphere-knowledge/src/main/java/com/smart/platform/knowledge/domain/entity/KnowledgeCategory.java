/**
 * @module 知识宝库模块
 * @fileName KnowledgeCategory
 * @desc 知识分类实体，对应数据库 sp_knowledge_category 表
 * @author Smart Platform Team
 * @createTime 2026-06-25
 */
package com.smart.platform.knowledge.domain.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.smart.platform.system.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.List;

/**
 * 知识分类实体
 * <p>
 * 存储知识分类基础信息，支持自定义主题色调与排序。
 * </p>
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("sp_knowledge_category")
public class KnowledgeCategory extends BaseEntity {

    private static final long serialVersionUID = 1L;

    /**
     * 分类名称
     */
    private String categoryName;

    /**
     * 分类编码（业务唯一标识）
     */
    private String categoryCode;

    /**
     * 父分类ID（顶级为null）
     */
    private Long parentId;

    /**
     * 领地色调偏移（存储主题变量名，如 primary / accent / secondary）
     */
    private String themeTint;

    /**
     * 排序权重（越小越靠前）
     */
    private Integer sort;

    /**
     * Element Plus 图标名
     */
    private String icon;

    /**
     * 分类描述
     */
    private String description;

    /**
     * 子分类列表（非数据库字段）
     */
    @TableField(exist = false)
    private List<KnowledgeCategory> children;
}
