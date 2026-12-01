/**
 * @module 知识宝库模块
 * @fileName KnowledgeFavoriteCategoryMapper
 * @desc 知识收藏分类数据访问层
 * @author Smart Platform Team
 * @createTime 2026-06-25
 */
package com.smart.platform.knowledge.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.smart.platform.knowledge.domain.entity.KnowledgeFavoriteCategory;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Delete;

/**
 * 知识收藏分类 Mapper 接口
 * <p>
 * 继承 MyBatis Plus 的 {@link BaseMapper}，自动获得单表 CRUD、分页、逻辑删除能力。
 * </p>
 */
@Mapper
public interface KnowledgeFavoriteCategoryMapper extends BaseMapper<KnowledgeFavoriteCategory> {

    /**
     * 物理删除收藏分类（绕过 MyBatis-Plus 逻辑删除机制）
     *
     * @param id 分类 ID
     * @return 影响行数
     */
    @Delete("DELETE FROM sp_knowledge_favorite_category WHERE id = #{id}")
    int physicalDeleteById(@Param("id") Long id);
}
