/**
 * @module 知识宝库模块
 * @fileName KnowledgeCategoryMapper
 * @desc 知识分类数据访问层
 * @author Smart Platform Team
 * @createTime 2026-06-25
 */
package com.smart.platform.knowledge.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.smart.platform.knowledge.domain.entity.KnowledgeCategory;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Delete;

import java.util.List;

/**
 * 知识分类 Mapper 接口
 * <p>
 * 继承 MyBatis Plus 的 {@link BaseMapper}，自动获得单表 CRUD、分页、逻辑删除能力。
 * </p>
 */
@Mapper
public interface KnowledgeCategoryMapper extends BaseMapper<KnowledgeCategory> {

    /**
     * 根据分类编码查询分类
     *
     * @param categoryCode 分类编码
     * @return 分类记录
     */
    @Select("SELECT * FROM sp_knowledge_category WHERE category_code = #{categoryCode} AND deleted = 0 LIMIT 1")
    KnowledgeCategory selectByCode(@Param("categoryCode") String categoryCode);

    /**
     * 物理删除目录分类（绕过 MyBatis-Plus 逻辑删除机制）
     *
     * @param id 分类 ID
     * @return 影响行数
     */
    @Delete("DELETE FROM sp_knowledge_category WHERE id = #{id}")
    int physicalDeleteById(@Param("id") Long id);

    /**
     * 批量物理删除目录分类
     *
     * @param ids 分类 ID 列表
     * @return 影响行数
     */
    @Delete("<script>DELETE FROM sp_knowledge_category WHERE id IN " +
            "<foreach collection='ids' item='id' open='(' separator=',' close=')'>#{id}</foreach></script>")
    int physicalDeleteBatchIds(@Param("ids") List<Long> ids);
}
