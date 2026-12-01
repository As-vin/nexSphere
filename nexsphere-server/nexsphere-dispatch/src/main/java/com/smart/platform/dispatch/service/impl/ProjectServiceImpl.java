/**
 * @module 调度中心模块
 * @fileName ProjectServiceImpl
 * @desc 项目档案业务逻辑实现
 * @author Smart Platform Team
 * @createTime 2026-06-21
 */
package com.smart.platform.dispatch.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.StringUtils;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.smart.platform.dispatch.domain.entity.Project;
import com.smart.platform.dispatch.domain.entity.ProjectRunRecord;
import com.smart.platform.dispatch.dto.ProjectQueryDTO;
import com.smart.platform.dispatch.dto.ProjectSaveDTO;
import com.smart.platform.dispatch.dto.ProjectVerifyResultDTO;
import com.smart.platform.dispatch.dto.ProjectAnalysisDTO;
import com.smart.platform.dispatch.mapper.ProjectMapper;
import com.smart.platform.dispatch.runner.ProjectProcessManager;
import com.smart.platform.dispatch.service.ProjectService;
import com.smart.platform.dispatch.service.ProjectAnalysisService;
import com.smart.platform.system.exception.BusinessException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;

/**
 * 项目档案 Service 实现
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ProjectServiceImpl extends ServiceImpl<ProjectMapper, Project> implements ProjectService {

    private final ProjectProcessManager processManager;
    private final com.smart.platform.dispatch.mapper.ProjectRunRecordMapper runRecordMapper;
    private final ProjectAnalysisService projectAnalysisService;

    /** 错误码段：调度中心 4000-4999 */
    private static final int ERR_PROJECT_NOT_FOUND = 4001;
    private static final int ERR_PROJECT_CODE_DUPLICATE = 4002;
    private static final int ERR_PROJECT_RUNNING = 4003;
    private static final int ERR_PROJECT_NOT_RUNNING = 4004;
    private static final int ERR_PROJECT_PATH_NOT_EXIST = 4005;
    private static final int ERR_PROJECT_TOOL_NOT_FOUND = 4006;
    private static final int ERR_PROJECT_VERIFY_FAIL = 4007;

    @Override
    public IPage<Project> getProjectPage(ProjectQueryDTO query) {
        LambdaQueryWrapper<Project> wrapper = new LambdaQueryWrapper<>();
        wrapper.and(StringUtils.isNotBlank(query.getKeyword()), w -> w
                        .like(Project::getProjectName, query.getKeyword())
                        .or()
                        .like(Project::getProjectCode, query.getKeyword()))
                .eq(StringUtils.isNotBlank(query.getLanguage()), Project::getLanguage, query.getLanguage())
                .eq(query.getSource() != null, Project::getSource, query.getSource())
                .eq(query.getRunStatus() != null, Project::getRunStatus, query.getRunStatus())
                .eq(query.getVerifyStatus() != null, Project::getVerifyStatus, query.getVerifyStatus())
                .orderByDesc(Project::getCreateTime);
        return page(new Page<>(query.getPageNum(), query.getPageSize()), wrapper);
    }

    @Override
    public Project getById(Long id) {
        Project project = super.getById(id);
        if (project == null) {
            throw new BusinessException(ERR_PROJECT_NOT_FOUND, "项目不存在");
        }
        return project;
    }

    @Override
    public void saveProject(ProjectSaveDTO dto) {
        // 校验项目代号唯一性
        Project exist = baseMapper.selectByCode(dto.getProjectCode());
        if (exist != null) {
            throw new BusinessException(ERR_PROJECT_CODE_DUPLICATE, "项目代号已存在");
        }
        Project project = new Project();
        BeanUtils.copyProperties(dto, project);
        if (project.getSource() == null) {
            project.setSource(4);
        }
        project.setVerifyStatus(0);
        project.setRunStatus(0);
        save(project);
    }

    @Override
    public void updateProject(ProjectSaveDTO dto) {
        if (dto.getId() == null) {
            throw new BusinessException(400, "项目ID不能为空");
        }
        Project project = getById(dto.getId());
        // 若修改了 projectCode，需校验唯一性
        if (!project.getProjectCode().equals(dto.getProjectCode())) {
            Project exist = baseMapper.selectByCode(dto.getProjectCode());
            if (exist != null && !exist.getId().equals(dto.getId())) {
                throw new BusinessException(ERR_PROJECT_CODE_DUPLICATE, "项目代号已存在");
            }
        }
        BeanUtils.copyProperties(dto, project);
        if (dto.getVerifyStatus() != null) {
            project.setVerifyStatus(dto.getVerifyStatus());
        }
        updateById(project);
    }

    @Override
    public void deleteProject(Long id) {
        Project project = getById(id);
        // 运行中的项目不可删除
        if (project.getRunStatus() != null && project.getRunStatus() == 1) {
            throw new BusinessException(ERR_PROJECT_RUNNING, "项目运行中不可删除");
        }
        removeById(id);
    }

    @Override
    public ProjectVerifyResultDTO verifyProject(Long id) {
        Project project = getById(id);
        return verifyWithStepsJson(project.getStartupStepsJson(), project.getStopStepsJson());
    }

    @Override
    public ProjectAnalysisDTO analyzeProject(Long id) {
        return projectAnalysisService.analyzeAndSave(id);
    }

    @Override
    public ProjectVerifyResultDTO verifyProjectWithConfig(Long id, String startupStepsJson, String stopStepsJson) {
        getById(id);
        return verifyWithStepsJson(startupStepsJson, stopStepsJson);
    }

    private ProjectVerifyResultDTO verifyWithStepsJson(String startupStepsJson, String stopStepsJson) {
        ProjectVerifyResultDTO result = new ProjectVerifyResultDTO();
        result.setOverallStatus(0);
        List<ProjectVerifyResultDTO.VerifyItem> items = new ArrayList<>();

        if ((StringUtils.isBlank(startupStepsJson) || "[]".equals(startupStepsJson.trim()))
                && (StringUtils.isBlank(stopStepsJson) || "[]".equals(stopStepsJson.trim()))) {
            ProjectVerifyResultDTO.VerifyItem item = new ProjectVerifyResultDTO.VerifyItem();
            item.setName("配置校验");
            item.setKey("steps");
            item.setProgress(100);
            item.setStatus(3);
            item.setFailReason("启动/停止步骤均未配置");
            item.setFixHint("请在运行配置中添加至少一条启动或停止步骤");
            items.add(item);
            result.setItems(items);
            result.setOverallStatus(2);
            return result;
        }

        List<Map<String, Object>> steps = new ArrayList<>();
        try {
            com.fasterxml.jackson.databind.ObjectMapper mapper = new com.fasterxml.jackson.databind.ObjectMapper();
            if (StringUtils.isNotBlank(startupStepsJson) && !"[]".equals(startupStepsJson.trim())) {
                List<Map<String, Object>> startupSteps = mapper.readValue(startupStepsJson, new com.fasterxml.jackson.core.type.TypeReference<List<Map<String, Object>>>() {});
                steps.addAll(startupSteps);
            }
            if (StringUtils.isNotBlank(stopStepsJson) && !"[]".equals(stopStepsJson.trim())) {
                List<Map<String, Object>> stopSteps = mapper.readValue(stopStepsJson, new com.fasterxml.jackson.core.type.TypeReference<List<Map<String, Object>>>() {});
                steps.addAll(stopSteps);
            }
        } catch (Exception e) {
            ProjectVerifyResultDTO.VerifyItem item = new ProjectVerifyResultDTO.VerifyItem();
            item.setName("配置校验");
            item.setKey("steps");
            item.setProgress(100);
            item.setStatus(3);
            item.setFailReason("步骤 JSON 解析异常");
            item.setFixHint("请检查运行配置格式是否正确");
            items.add(item);
            result.setItems(items);
            result.setOverallStatus(2);
            return result;
        }

        if (steps.isEmpty()) {
            ProjectVerifyResultDTO.VerifyItem item = new ProjectVerifyResultDTO.VerifyItem();
            item.setName("配置校验");
            item.setKey("steps");
            item.setProgress(100);
            item.setStatus(3);
            item.setFailReason("步骤未配置");
            item.setFixHint("请在运行配置中添加至少一条步骤");
            items.add(item);
            result.setItems(items);
            result.setOverallStatus(2);
            return result;
        }

        for (int i = 0; i < steps.size(); i++) {
            Map<String, Object> step = steps.get(i);
            String name = step.get("name") != null ? step.get("name").toString() : "";
            String displayName = StringUtils.isBlank(name) ? "未命名运行项" : name;
            Integer type = step.get("type") instanceof Number ? ((Number) step.get("type")).intValue() : 1;
            String path = step.get("path") != null ? step.get("path").toString() : "";

            ProjectVerifyResultDTO.VerifyItem item = new ProjectVerifyResultDTO.VerifyItem();
            item.setName(displayName + "验证");
            item.setKey("step_" + i);
            item.setProgress(0);
            item.setStatus(1);
            item.setRelatedField("startupStepsJson");

            if (StringUtils.isBlank(name)) {
                item.setStatus(3);
                item.setProgress(100);
                item.setFailReason("运行项名称未填写");
                item.setFixHint("请填写运行项名称");
                items.add(item);
                continue;
            }

            if (type != 4 && type != 5 && StringUtils.isBlank(path)) {
                item.setStatus(3);
                item.setProgress(100);
                item.setFailReason(displayName + "的执行路径未填写");
                item.setFixHint("请填写执行路径");
                items.add(item);
                continue;
            }

            if (type != 4 && type != 5) {
                File dir = new File(path);
                if (!dir.exists() || !dir.isDirectory()) {
                    item.setStatus(3);
                    item.setProgress(100);
                    item.setFailReason(displayName + "的执行路径不存在：" + path);
                    item.setFixHint("请检查执行路径是否正确");
                    items.add(item);
                    continue;
                }
            }

            if (type == 1) {
                Object cmdsObj = step.get("commands");
                List<String> commands = new ArrayList<>();
                if (cmdsObj instanceof List) {
                    for (Object o : (List<?>) cmdsObj) {
                        if (o != null) commands.add(o.toString());
                    }
                }
                if (commands.isEmpty()) {
                    item.setStatus(3);
                    item.setProgress(100);
                    item.setFailReason(displayName + "的命令行命令未配置");
                    item.setFixHint("请至少添加一条命令行命令");
                    items.add(item);
                    continue;
                }
            } else if (type == 4) {
                String dockerCmd = step.get("dockerCmd") != null ? step.get("dockerCmd").toString() : "";
                if (StringUtils.isBlank(dockerCmd)) {
                    item.setStatus(3);
                    item.setProgress(100);
                    item.setFailReason(displayName + "的容器化命令未填写");
                    item.setFixHint("请填写容器化命令");
                    items.add(item);
                    continue;
                }
            } else if (type == 5) {
                Integer portObj = step.get("port") instanceof Number ? ((Number) step.get("port")).intValue() : null;
                int port = portObj != null ? portObj : 0;
                if (port < 1 || port > 65535) {
                    item.setStatus(3);
                    item.setProgress(100);
                    item.setFailReason(displayName + "的端口号无效");
                    item.setFixHint("请填写有效的端口号（1-65535）");
                    items.add(item);
                    continue;
                }
            } else {
                String execFile = step.get("execFile") != null ? step.get("execFile").toString() : "";
                if (StringUtils.isBlank(execFile)) {
                    item.setStatus(3);
                    item.setProgress(100);
                    item.setFailReason(displayName + "的执行文件未选择");
                    item.setFixHint("请选择执行文件");
                    items.add(item);
                    continue;
                }
                File fullFile = new File(path, execFile);
                if (!fullFile.exists()) {
                    item.setStatus(3);
                    item.setProgress(100);
                    item.setFailReason(displayName + "的执行文件不存在：" + fullFile.getAbsolutePath());
                    item.setFixHint("请检查执行文件路径是否正确");
                    items.add(item);
                    continue;
                }
            }

            item.setStatus(2);
            item.setProgress(100);
            items.add(item);
        }

        boolean hasFail = items.stream().anyMatch(it -> it.getStatus() == 3);
        result.setItems(items);
        result.setOverallStatus(hasFail ? 2 : 1);
        return result;
    }

    @Override
    public void confirmVerify(Long id) {
        Project project = getById(id);
        project.setVerifyStatus(1);
        project.setVerifyMsg(null);
        updateById(project);

        ProjectRunRecord record = new ProjectRunRecord();
        record.setProjectId(project.getId());
        record.setAction(3);
        record.setResult(1);
        record.setMessage("一键验证通过");
        runRecordMapper.insert(record);
    }

    @Override
    public Map<String, Object> startProject(Long id) {
        Project project = getById(id);
        if (project.getRunStatus() != null && project.getRunStatus() == 1) {
            throw new BusinessException(ERR_PROJECT_RUNNING, "项目已在运行中");
        }
        if (project.getVerifyStatus() == null || project.getVerifyStatus() != 1) {
            throw new BusinessException(ERR_PROJECT_VERIFY_FAIL, "项目未通过验证，请先执行验证");
        }
        Map<String, Object> result = processManager.startProject(project);
        boolean success = Boolean.TRUE.equals(result.get("success"));
        project.setRunStatus(success ? 1 : 0);
        if (success) {
            project.setLastStartTime(LocalDateTime.now());
            Object pid = result.get("pid");
            if (pid != null) {
                project.setLastPid(Long.valueOf(pid.toString()));
            }
        }
        updateById(project);

        ProjectRunRecord record = new ProjectRunRecord();
        record.setProjectId(project.getId());
        record.setAction(1);
        record.setResult(success ? 1 : 2);
        record.setMessage(result.get("message") != null ? result.get("message").toString() : "");
        record.setPid(project.getLastPid());
        runRecordMapper.insert(record);
        return result;
    }

    @Override
    public Map<String, Object> stopProject(Long id) {
        Project project = getById(id);
        if (project.getRunStatus() == null || project.getRunStatus() != 1) {
            throw new BusinessException(ERR_PROJECT_NOT_RUNNING, "项目未在运行");
        }
        Map<String, Object> result = processManager.stopProject(project);
        boolean success = Boolean.TRUE.equals(result.get("success"));
        project.setRunStatus(0);
        if (success) {
            project.setLastStopTime(LocalDateTime.now());
        }
        updateById(project);

        ProjectRunRecord record = new ProjectRunRecord();
        record.setProjectId(project.getId());
        record.setAction(2);
        record.setResult(success ? 1 : 2);
        record.setMessage(result.get("message") != null ? result.get("message").toString() : "");
        runRecordMapper.insert(record);
        return result;
    }

    @Override
    public List<String> getProjectLogs(Long id, int lines) {
        Project project = getById(id);
        File logFile = processManager.getLogFile(project.getId());
        if (!logFile.exists()) {
            return new ArrayList<>();
        }
        LinkedList<String> result = new LinkedList<>();
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(new FileInputStream(logFile), StandardCharsets.UTF_8))) {
            String line;
            while ((line = reader.readLine()) != null) {
                result.addLast(line);
                if (result.size() > lines) {
                    result.removeFirst();
                }
            }
        } catch (IOException e) {
            log.error("读取项目日志失败, projectId={}", id, e);
        }
        return new ArrayList<>(result);
    }

    @Override
    public File getLogFile(Long id) {
        getById(id);
        return processManager.getLogFile(id);
    }

    @Override
    public void clearProjectLogs(Long id) {
        getById(id);
        processManager.clearLogFile(id);
    }
}
