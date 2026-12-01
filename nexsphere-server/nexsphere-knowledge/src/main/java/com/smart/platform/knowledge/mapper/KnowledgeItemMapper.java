/**
 * @module 知识宝库模块
 * @fileName KnowledgeItemMapper
 * @desc 知识条目数据访问层
 * @author Smart Platform Team
 * @createTime 2026-06-25
 */
package com.smart.platform.knowledge.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.smart.platform.knowledge.domain.entity.KnowledgeItem;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * 知识条目 Mapper 接口
 * <p>
 * 继承 MyBatis Plus 的 {@link BaseMapper}，自动获得单表 CRUD、分页、逻辑删除能力。
 * </p>
 */
@Mapper
public interface KnowledgeItemMapper extends BaseMapper<KnowledgeItem> {

    /**
     * 根据分类 ID 查询条目列表
     *
     * @param categoryId 分类 ID
     * @return 条目列表
     */
    @Select("SELECT * FROM sp_knowledge_item WHERE category_id = #{categoryId} AND deleted = 0 ORDER BY is_pinned DESC, create_time DESC")
    List<KnowledgeItem> selectByCategoryId(@Param("categoryId") Long categoryId);

    /**
     * 全域搜索：按标题或内容模糊匹配
     *
     * @param keyword 关键词
     * @return 条目列表
     */
    @Select("SELECT * FROM sp_knowledge_item WHERE (title LIKE CONCAT('%',#{keyword},'%') OR content LIKE CONCAT('%',#{keyword},'%')) AND deleted = 0 ORDER BY create_time DESC")
    List<KnowledgeItem> searchByKeyword(@Param("keyword") String keyword);
}
