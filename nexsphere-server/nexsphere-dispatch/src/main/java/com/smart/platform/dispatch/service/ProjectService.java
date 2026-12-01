/**
 * @module 调度中心模块
 * @fileName ProjectService
 * @desc 项目档案业务逻辑接口
 * @author Smart Platform Team
 * @createTime 2026-06-21
 */
package com.smart.platform.dispatch.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.smart.platform.dispatch.domain.entity.Project;
import com.smart.platform.dispatch.dto.ProjectQueryDTO;
import com.smart.platform.dispatch.dto.ProjectSaveDTO;
import com.smart.platform.dispatch.dto.ProjectAnalysisDTO;
import com.smart.platform.dispatch.dto.ProjectVerifyResultDTO;

import java.util.List;
import java.util.Map;

/**
 * 项目档案 Service 接口
 */
public interface ProjectService {

    /**
     * 分页查询项目列表
     *
     * @param query 查询条件
     * @return 分页结果
     */
    IPage<Project> getProjectPage(ProjectQueryDTO query);

    /**
     * 根据ID查询项目详情
     *
     * @param id 项目ID
     * @return 项目详情
     */
    Project getById(Long id);

    /**
     * 保存项目
     *
     * @param dto 项目信息
     */
    void saveProject(ProjectSaveDTO dto);

    /**
     * 更新项目
     *
     * @param dto 项目信息
     */
    void updateProject(ProjectSaveDTO dto);

    /**
     * 删除项目（逻辑删除）
     *
     * @param id 项目ID
     */
    void deleteProject(Long id);

    /**
     * 验证项目环境（基于数据库配置）
     *
     * @param id 项目ID
     * @return 验证结果
     */
    ProjectVerifyResultDTO verifyProject(Long id);

    /** Analyze project manifests and persist its detected technical profile. */
    ProjectAnalysisDTO analyzeProject(Long id);

    /**
     * 验证项目环境（基于传入的配置）
     *
     * @param id 项目ID
     * @param startupStepsJson 启动步骤JSON
     * @param stopStepsJson 停止步骤JSON
     * @return 验证结果
     */
    ProjectVerifyResultDTO verifyProjectWithConfig(Long id, String startupStepsJson, String stopStepsJson);

    /**
     * 确认验证通过
     *
     * @param id 项目ID
     */
    void confirmVerify(Long id);

    /**
     * 启动项目
     *
     * @param id 项目ID
     * @return 启动结果
     */
    Map<String, Object> startProject(Long id);

    /**
     * 停止项目
     *
     * @param id 项目ID
     * @return 停止结果
     */
    Map<String, Object> stopProject(Long id);

    /**
     * 查询项目日志（最近N行）
     *
     * @param id 项目ID
     * @param lines 行数
     * @return 日志内容列表
     */
    List<String> getProjectLogs(Long id, int lines);

    /**
     * 下载项目日志文件路径
     *
     * @param id 项目ID
     * @return 日志文件
     */
    java.io.File getLogFile(Long id);

    /**
     * 清空项目日志文件
     *
     * @param id 项目ID
     */
    void clearProjectLogs(Long id);
}
