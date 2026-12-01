/**
 * @module 知识宝库模块
 * @fileName KnowledgeFavoriteCategory
 * @desc 知识收藏分类实体，对应数据库 sp_knowledge_favorite_category 表
 * @author Smart Platform Team
 * @createTime 2026-06-25
 */
package com.smart.platform.knowledge.domain.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.smart.platform.system.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 知识收藏分类实体
 * <p>
 * 存储知识收藏分类基础信息，扁平结构，无父子级。
 * 系统默认保留 id=0 的「全部收藏」分类，不可删除与编辑。
 * </p>
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("sp_knowledge_favorite_category")
public class KnowledgeFavoriteCategory extends BaseEntity {

    private static final long serialVersionUID = 1L;

    /**
     * 分类名称
     */
    private String categoryName;

    /**
     * 排序权重（越小越靠前）
     */
    private Integer sort;
}
