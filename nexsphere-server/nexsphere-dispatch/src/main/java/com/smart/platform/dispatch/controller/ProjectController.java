/**
 * @module 调度中心模块
 * @fileName ProjectController
 * @desc 项目档案 REST API 控制器
 * @author Smart Platform Team
 * @createTime 2026-06-21
 */
package com.smart.platform.dispatch.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.smart.platform.dispatch.domain.entity.Project;
import com.smart.platform.dispatch.dto.ProjectQueryDTO;
import com.smart.platform.dispatch.dto.ProjectSaveDTO;
import com.smart.platform.dispatch.dto.ProjectVerifyResultDTO;
import com.smart.platform.dispatch.dto.ProjectAnalysisDTO;
import com.smart.platform.dispatch.service.ProjectService;
import com.smart.platform.system.result.Result;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.io.File;
import java.io.FileInputStream;
import java.io.OutputStream;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;

/**
 * 项目档案接口控制器
 * <p>
 * 所有接口统一返回 {@link Result} 包装对象，仅使用 GET/POST 两种请求方式。
 * </p>
 */
@RestController
@RequestMapping("/api/v1/dispatch/project")
@RequiredArgsConstructor
public class ProjectController {

    private final ProjectService projectService;

    /**
     * @api {GET} /api/v1/dispatch/project/page 分页查询项目列表
     * @apiName getProjectPage
     * @apiGroup 调度中心
     * @apiDesc 支持按名称/代号模糊查询、按语言/状态/运行状态筛选的分页列表
     * @param query 查询条件
     * @return 分页项目列表
     */
    @GetMapping("/page")
    public Result<IPage<Project>> getProjectPage(ProjectQueryDTO query) {
        return Result.success(projectService.getProjectPage(query));
    }

    /**
     * @api {GET} /api/v1/dispatch/project/detail/{id} 查询项目详情
     * @apiName getProjectDetail
     * @apiGroup 调度中心
     * @apiDesc 根据项目ID查询详情
     * @param id 项目ID
     * @return 项目详情
     */
    @GetMapping("/detail/{id}")
    public Result<Project> getProjectDetail(@PathVariable Long id) {
        return Result.success(projectService.getById(id));
    }

    /**
     * @api {POST} /api/v1/dispatch/project/save 新增项目
     * @apiName saveProject
     * @apiGroup 调度中心
     * @apiDesc 新增项目档案，系统自动校验 projectCode 唯一性
     * @param dto 项目信息
     * @return 成功提示
     */
    @PostMapping("/save")
    public Result<Void> saveProject(@RequestBody ProjectSaveDTO dto) {
        projectService.saveProject(dto);
        return Result.success();
    }

    /**
     * @api {POST} /api/v1/dispatch/project/update 更新项目
     * @apiName updateProject
     * @apiGroup 调度中心
     * @apiDesc 更新项目档案，若修改 projectCode 需重新校验唯一性
     * @param dto 项目信息（必须包含 id）
     * @return 成功提示
     */
    @PostMapping("/update")
    public Result<Void> updateProject(@RequestBody ProjectSaveDTO dto) {
        projectService.updateProject(dto);
        return Result.success();
    }

    /**
     * @api {POST} /api/v1/dispatch/project/delete/{id} 删除项目
     * @apiName deleteProject
     * @apiGroup 调度中心
     * @apiDesc 逻辑删除项目，运行中的项目不可删除
     * @param id 项目ID
     * @return 成功提示
     */
    @PostMapping("/delete/{id}")
    public Result<Void> deleteProject(@PathVariable Long id) {
        projectService.deleteProject(id);
        return Result.success();
    }

    /**
     * @api {POST} /api/v1/dispatch/project/verify/{id} 验证项目环境（基于数据库配置）
     * @apiName verifyProject
     * @apiGroup 调度中心
     * @apiDesc 一键验证项目启动项配置（读取数据库当前配置）
     * @param id 项目ID
     * @return 验证结果（含每项进度与失败原因）
     */
    @PostMapping("/verify/{id}")
    public Result<ProjectVerifyResultDTO> verifyProject(@PathVariable Long id) {
        return Result.success(projectService.verifyProject(id));
    }

    @PostMapping("/analyze/{id}")
    public Result<ProjectAnalysisDTO> analyzeProject(@PathVariable Long id) {
        return Result.success(projectService.analyzeProject(id));
    }

    /**
     * @api {POST} /api/v1/dispatch/project/verify-with-config/{id} 验证项目环境（基于传入配置）
     * @apiName verifyProjectWithConfig
     * @apiGroup 调度中心
     * @apiDesc 一键验证项目启动项配置（基于前端传入的配置，未保存也可验证）
     * @param id 项目ID
     * @param startupStepsJson 启动步骤JSON
     * @param stopStepsJson 停止步骤JSON
     * @return 验证结果（含每项进度与失败原因）
     */
    @PostMapping("/verify-with-config/{id}")
    public Result<ProjectVerifyResultDTO> verifyProjectWithConfig(@PathVariable Long id,
                                                                   @RequestParam String startupStepsJson,
                                                                   @RequestParam String stopStepsJson) {
        return Result.success(projectService.verifyProjectWithConfig(id, startupStepsJson, stopStepsJson));
    }

    /**
     * @api {POST} /api/v1/dispatch/project/verify/confirm/{id} 确认验证通过
     * @apiName confirmVerify
     * @apiGroup 调度中心
     * @apiDesc 一键验证全部通过后，确认将项目状态更新为验证成功
     * @param id 项目ID
     * @return 成功提示
     */
    @PostMapping("/verify/confirm/{id}")
    public Result<Void> confirmVerify(@PathVariable Long id) {
        projectService.confirmVerify(id);
        return Result.success();
    }

    /**
     * @api {POST} /api/v1/dispatch/project/start/{id} 启动项目
     * @apiName startProject
     * @apiGroup 调度中心
     * @apiDesc 按配置步骤启动项目，验证通过后执行
     * @param id 项目ID
     * @return 启动结果
     */
    @PostMapping("/start/{id}")
    public Result<Map<String, Object>> startProject(@PathVariable Long id) {
        return Result.success(projectService.startProject(id));
    }

    /**
     * @api {POST} /api/v1/dispatch/project/stop/{id} 停止项目
     * @apiName stopProject
     * @apiGroup 调度中心
     * @apiDesc 停止正在运行的项目进程
     * @param id 项目ID
     * @return 停止结果
     */
    @PostMapping("/stop/{id}")
    public Result<Map<String, Object>> stopProject(@PathVariable Long id) {
        return Result.success(projectService.stopProject(id));
    }

    /**
     * @api {POST} /api/v1/dispatch/project/log/{id} 查询项目日志
     * @apiName getProjectLogs
     * @apiGroup 调度中心
     * @apiDesc 查询项目最近日志行（默认500行）
     * @param id 项目ID
     * @param lines 行数（可选，默认500）
     * @return 日志内容列表
     */
    @PostMapping("/log/{id}")
    public Result<List<String>> getProjectLogs(@PathVariable Long id,
                                               @RequestParam(required = false, defaultValue = "500") Integer lines) {
        return Result.success(projectService.getProjectLogs(id, lines));
    }

    /**
     * @api {GET} /api/v1/dispatch/project/log/download/{id} 下载项目日志
     * @apiName downloadProjectLog
     * @apiGroup 调度中心
     * @apiDesc 下载项目日志文件
     * @param id 项目ID
     * @param response HTTP响应
     */
    @GetMapping("/log/download/{id}")
    public void downloadProjectLog(@PathVariable Long id, HttpServletResponse response) {
        File logFile = projectService.getLogFile(id);
        if (!logFile.exists()) {
            response.setStatus(404);
            return;
        }
        response.setContentType("application/octet-stream");
        String filename = URLEncoder.encode(logFile.getName(), StandardCharsets.UTF_8).replaceAll("\\+", "%20");
        response.setHeader("Content-Disposition", "attachment; filename=" + filename);
        try (FileInputStream fis = new FileInputStream(logFile);
             OutputStream os = response.getOutputStream()) {
            byte[] buffer = new byte[4096];
            int len;
            while ((len = fis.read(buffer)) != -1) {
                os.write(buffer, 0, len);
            }
            os.flush();
        } catch (Exception e) {
            throw new RuntimeException("下载日志文件失败", e);
        }
    }

    /**
     * @api {POST} /api/v1/dispatch/project/log/clear/{id} 清空项目日志
     * @apiName clearProjectLog
     * @apiGroup 调度中心
     * @apiDesc 清空项目日志文件内容
     * @param id 项目ID
     * @return 成功提示
     */
    @PostMapping("/log/clear/{id}")
    public Result<Void> clearProjectLog(@PathVariable Long id) {
        projectService.clearProjectLogs(id);
        return Result.success();
    }
}
