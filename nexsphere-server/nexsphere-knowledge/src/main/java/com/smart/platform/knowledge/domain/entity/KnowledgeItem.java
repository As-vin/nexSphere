/**
 * @module 知识宝库模块
 * @fileName KnowledgeItem
 * @desc 知识条目实体，对应数据库 sp_knowledge_item 表
 * @author Smart Platform Team
 * @createTime 2026-06-25
 */
package com.smart.platform.knowledge.domain.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.smart.platform.system.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 知识条目实体
 * <p>
 * 存储具体知识内容，支持富文本、附件、标签、收藏、归档等状态管理。
 * </p>
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("sp_knowledge_item")
public class KnowledgeItem extends BaseEntity {

    private static final long serialVersionUID = 1L;

    /**
     * 所属分类 ID（关联 sp_knowledge_category.id）
     */
    private Long categoryId;

    /**
     * 知识标题
     */
    private String title;

    /**
     * 正文内容（HTML 富文本）
     */
    private String content;

    /**
     * 条目类型：NOTE-文字笔记 / PDF-PDF文档 / IMAGE-图片 / AUDIO-音频 / VIDEO-视频 / LINK-链接
     */
    private String itemType;

    /**
     * 附件文件 URL
     */
    private String fileUrl;

    /**
     * 缩略图 URL
     */
    private String thumbnailUrl;

    /**
     * 封面附件 ID（关联 sp_attachment.id）
     */
    private Long coverId;

    /**
     * 标签数组（JSON 格式，如 ["Vue", "架构"]）
     */
    private String tags;

    /**
     * 是否收藏（0-否, 1-是）
     */
    private Integer isFavorite;

    /**
     * 收藏分类ID（关联 sp_knowledge_favorite_category.id）
     */
    private Long favoriteCategoryId;

    /**
     * 是否置顶（0-否, 1-是）
     */
    private Integer isPinned;

    /**
     * 批注笔记数量
     */
    private Integer noteCount;

    /**
     * 状态（0-归档, 1-正常）
     */
    private Integer status;
}
