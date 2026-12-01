/**
 * @module 调度中心模块
 * @fileName ProjectMapper
 * @desc 项目档案数据访问层
 * @author Smart Platform Team
 * @createTime 2026-06-21
 */
package com.smart.platform.dispatch.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.smart.platform.dispatch.domain.entity.Project;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.util.List;
import java.util.Map;

/**
 * 项目档案 Mapper 接口
 * <p>
 * 继承 MyBatis Plus 的 {@link BaseMapper}，自动获得单表 CRUD、分页、逻辑删除能力。
 * </p>
 */
@Mapper
public interface ProjectMapper extends BaseMapper<Project> {

    /**
     * 根据项目代号查询项目
     *
     * @param projectCode 项目代号
     * @return 项目记录
     */
    @Select("SELECT * FROM sp_project WHERE project_code = #{projectCode} AND deleted = 0 LIMIT 1")
    Project selectByCode(@Param("projectCode") String projectCode);

    /**
     * 查询需要拆分 steps_json 的迁移记录
     *
     * @return 需要迁移的记录列表
     */
    @Select("SELECT id, steps_json FROM sp_project WHERE steps_json IS NOT NULL AND steps_json != '' AND steps_json != '[]' AND (startup_steps_json IS NULL OR startup_steps_json = '') AND (stop_steps_json IS NULL OR stop_steps_json = '')")
    List<Map<String, Object>> selectNeedMigrate();

    /**
     * 更新拆分后的启动/停止步骤 JSON
     *
     * @param id               项目ID
     * @param startupStepsJson 启动步骤 JSON
     * @param stopStepsJson    停止步骤 JSON
     */
    @Update("UPDATE sp_project SET startup_steps_json = #{startupStepsJson}, stop_steps_json = #{stopStepsJson} WHERE id = #{id}")
    void updateStepsJson(@Param("id") Long id, @Param("startupStepsJson") String startupStepsJson, @Param("stopStepsJson") String stopStepsJson);
}
