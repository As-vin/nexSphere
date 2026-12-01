/**
 * @module 调度中心模块
 * @fileName ProjectProcessManager
 * @desc 项目进程管理器，负责项目的启动、停止、日志采集与自动打开
 * @author Smart Platform Team
 * @createTime 2026-06-21
 */
package com.smart.platform.dispatch.runner;

import com.smart.platform.dispatch.domain.entity.Project;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * 项目进程管理器
 * <p>
 * 使用 {@link ProcessBuilder} 管理项目进程生命周期，独立线程采集进程输出写入日志文件。
 * </p>
 */
@Slf4j
@Component
public class ProjectProcessManager {

    /** 进程缓存：projectId -> List<Process> */
    private final Map<Long, List<Process>> processMap = new ConcurrentHashMap<>();

    /** 正在停止的项目标记：projectId -> true */
    private final Map<Long, Boolean> stoppingMap = new ConcurrentHashMap<>();

    /** 日志写入线程池 */
    private final ExecutorService logExecutor = Executors.newCachedThreadPool();

    /** 日志根目录 */
    private static final String LOG_BASE_DIR = "logs/dispatch";

    /**
     * 启动项目
     *
     * @param project 项目信息
     * @return 启动结果
     */
    public Map<String, Object> startProject(Project project) {
        stoppingMap.remove(project.getId());
        Map<String, Object> result = new java.util.HashMap<>();
        String localPath = project.getLocalPath();
        String startupStepsJson = project.getStartupStepsJson();

        // 解析启动步骤
        java.util.List<Map<String, Object>> steps = parseSteps(startupStepsJson);
        if (steps.isEmpty()) {
            result.put("success", false);
            result.put("message", "未配置启动步骤，请在运行配置中添加");
            return result;
        }

        StringBuilder logBuilder = new StringBuilder();
        long pid = -1;
        boolean hasError = false;
        String os = System.getProperty("os.name").toLowerCase();

        for (Map<String, Object> step : steps) {
            String kind = step.get("kind") != null ? step.get("kind").toString() : "start";
            if (!"start".equals(kind)) {
                continue;
            }
            String name = step.get("name") != null ? step.get("name").toString() : "未命名步骤";
            Integer type = step.get("type") instanceof Number ? ((Number) step.get("type")).intValue() : 1;
            String stepPath = step.get("path") != null ? step.get("path").toString() : "";
            Boolean autoRun = step.get("autoRun") instanceof Boolean ? (Boolean) step.get("autoRun") : true;

            if (!autoRun) {
                continue;
            }

            File stepWorkDir = stepPath.isBlank()
                                ? (localPath != null && !localPath.isBlank() ? new File(localPath) : new File("."))
                                : new File(stepPath);
            if (type != 4 && (!stepWorkDir.exists() || !stepWorkDir.isDirectory())) {
                hasError = true;
                logBuilder.append("[").append(name).append("] 工作目录不存在：").append(stepWorkDir.getAbsolutePath()).append("\n");
                continue;
            }

            if (type == 1) {
                // 命令行模式
                Object cmdsObj = step.get("commands");
                List<String> commands = new ArrayList<>();
                if (cmdsObj instanceof List) {
                    for (Object o : (List<?>) cmdsObj) {
                        if (o != null && !o.toString().isBlank()) {
                            commands.add(o.toString());
                        }
                    }
                }
                // 兼容旧格式
                if (commands.isEmpty() && step.get("command") != null) {
                    String cmd = step.get("command").toString();
                    if (!cmd.isBlank()) {
                        commands.add(cmd);
                    }
                }
                for (String command : commands) {
                    if (command.isBlank()) continue;
                    logBuilder.append("[").append(name).append("] ").append(command).append("\n");
                    try {
                        ProcessBuilder pb = createProcessBuilder(command, os);
                        pb.directory(stepWorkDir);
                        pb.redirectErrorStream(true);
                        Process process = pb.start();
                        pid = process.pid();
                        processMap.computeIfAbsent(project.getId(), k -> new ArrayList<>()).add(process);
                        captureProcessOutput(project.getId(), process, name, false);
                        Thread.sleep(800);
                        if (!process.isAlive()) {
                            int exitCode = process.exitValue();
                            if (exitCode != 0) {
                                hasError = true;
                                logBuilder.append("步骤失败，退出码：").append(exitCode).append("\n");
                            }
                        }
                    } catch (Exception e) {
                        hasError = true;
                        logBuilder.append("步骤异常：").append(e.getMessage()).append("\n");
                        log.error("启动项目步骤失败, projectId={}, step={}", project.getId(), name, e);
                    }
                }
            } else if (type == 4) {
                // 容器模式
                String dockerCmd = step.get("dockerCmd") != null ? step.get("dockerCmd").toString() : "";
                if (dockerCmd.isBlank()) {
                    hasError = true;
                    logBuilder.append("[").append(name).append("] 容器化命令未配置\n");
                    continue;
                }
                logBuilder.append("[").append(name).append("] ").append(dockerCmd).append("\n");
                try {
                    ProcessBuilder pb = createProcessBuilder(dockerCmd, os);
                    pb.directory(stepWorkDir);
                    pb.redirectErrorStream(true);
                    Process process = pb.start();
                    pid = process.pid();
                    processMap.computeIfAbsent(project.getId(), k -> new ArrayList<>()).add(process);
                    captureProcessOutput(project.getId(), process, name, false);
                    Thread.sleep(800);
                    if (!process.isAlive()) {
                        int exitCode = process.exitValue();
                        if (exitCode != 0) {
                            hasError = true;
                            logBuilder.append("步骤失败，退出码：").append(exitCode).append("\n");
                        }
                    }
                } catch (Exception e) {
                    hasError = true;
                    logBuilder.append("步骤异常：").append(e.getMessage()).append("\n");
                    log.error("启动项目步骤失败, projectId={}, step={}", project.getId(), name, e);
                }
            } else {
                // 脚本或双击运行
                String execFile = step.get("execFile") != null ? step.get("execFile").toString() : "";
                // 兼容旧格式
                if (execFile.isBlank() && step.get("command") != null) {
                    execFile = step.get("command").toString();
                }
                if (execFile.isBlank()) {
                    hasError = true;
                    logBuilder.append("[").append(name).append("] 执行文件未配置\n");
                    continue;
                }
                File fullFile = new File(stepWorkDir, execFile);
                String fullPath = fullFile.exists() ? fullFile.getAbsolutePath() : execFile;
                logBuilder.append("[").append(name).append("] ").append(fullPath).append("\n");
                try {
                    ProcessBuilder pb;
                    if (type == 3 && os.contains("win")) {
                        // 双击运行模式：使用 cmd /c start 模拟
                        pb = new ProcessBuilder("cmd", "/c", "start", "", fullPath);
                    } else {
                        pb = createProcessBuilder(fullPath, os);
                    }
                    pb.directory(stepWorkDir);
                    pb.redirectErrorStream(true);
                    Process process = pb.start();
                    pid = process.pid();
                    processMap.computeIfAbsent(project.getId(), k -> new ArrayList<>()).add(process);
                    captureProcessOutput(project.getId(), process, name, false);
                    Thread.sleep(800);
                    if (!process.isAlive()) {
                        int exitCode = process.exitValue();
                        if (exitCode != 0) {
                            hasError = true;
                            logBuilder.append("步骤失败，退出码：").append(exitCode).append("\n");
                        }
                    }
                } catch (Exception e) {
                    hasError = true;
                    logBuilder.append("步骤异常：").append(e.getMessage()).append("\n");
                    log.error("启动项目步骤失败, projectId={}, step={}", project.getId(), name, e);
                }
            }
        }

        if (hasError) {
            result.put("success", false);
            result.put("message", "启动过程中出现异常，请查看日志");
            return result;
        }

        result.put("success", true);
        result.put("message", "项目启动成功");
        result.put("pid", pid);

        return result;
    }

    /**
     * 停止项目
     *
     * @param project 项目信息
     * @return 停止结果
     */
    public Map<String, Object> stopProject(Project project) {
        stoppingMap.put(project.getId(), true);
        Map<String, Object> result = new java.util.HashMap<>();
        try {
            doStopProject(project, result);
        } finally {
            // 保留 stoppingMap 标记，供异步日志采集线程检测；下次启动时清除
        }
        return result;
    }

    private void doStopProject(Project project, Map<String, Object> result) {
        String localPath = project.getLocalPath();
        String stopStepsJson = project.getStopStepsJson();
        String os = System.getProperty("os.name").toLowerCase();

        // 先执行停止配置中的步骤
        java.util.List<Map<String, Object>> steps = parseSteps(stopStepsJson);
        if (!steps.isEmpty()) {
            StringBuilder logBuilder = new StringBuilder();
            boolean hasError = false;

            for (Map<String, Object> step : steps) {
                String name = step.get("name") != null ? step.get("name").toString() : "未命名步骤";
                Integer type = step.get("type") instanceof Number ? ((Number) step.get("type")).intValue() : 1;
                String stepPath = step.get("path") != null ? step.get("path").toString() : "";
                File stepWorkDir = stepPath.isBlank()
                                    ? (localPath != null && !localPath.isBlank() ? new File(localPath) : new File("."))
                                    : new File(stepPath);

                if (type != 4 && type != 5 && (!stepWorkDir.exists() || !stepWorkDir.isDirectory())) {
                    hasError = true;
                    logBuilder.append("[").append(name).append("] 工作目录不存在：").append(stepWorkDir.getAbsolutePath()).append("\n");
                    continue;
                }

                if (type == 1) {
                    Object cmdsObj = step.get("commands");
                    List<String> commands = new ArrayList<>();
                    if (cmdsObj instanceof List) {
                        for (Object o : (List<?>) cmdsObj) {
                            if (o != null && !o.toString().isBlank()) {
                                commands.add(o.toString());
                            }
                        }
                    }
                    if (commands.isEmpty() && step.get("command") != null) {
                        String cmd = step.get("command").toString();
                        if (!cmd.isBlank()) {
                            commands.add(cmd);
                        }
                    }
                    for (String command : commands) {
                        if (command.isBlank()) continue;
                        logBuilder.append("[").append(name).append("] ").append(command).append("\n");
                        try {
                            ProcessBuilder pb = createProcessBuilder(command, os);
                            pb.directory(stepWorkDir);
                            pb.redirectErrorStream(true);
                            Process proc = pb.start();
                            captureProcessOutput(project.getId(), proc, name, true);
                            proc.waitFor(10, java.util.concurrent.TimeUnit.SECONDS);
                        } catch (Exception e) {
                            hasError = true;
                            logBuilder.append("步骤异常：").append(e.getMessage()).append("\n");
                            log.error("停止项目步骤失败, projectId={}, step={}", project.getId(), name, e);
                        }
                    }
                } else if (type == 4) {
                    String dockerCmd = step.get("dockerCmd") != null ? step.get("dockerCmd").toString() : "";
                    if (!dockerCmd.isBlank()) {
                        logBuilder.append("[").append(name).append("] ").append(dockerCmd).append("\n");
                        try {
                            ProcessBuilder pb = createProcessBuilder(dockerCmd, os);
                            pb.directory(stepWorkDir);
                            pb.redirectErrorStream(true);
                            Process proc = pb.start();
                            captureProcessOutput(project.getId(), proc, name, true);
                            proc.waitFor(10, java.util.concurrent.TimeUnit.SECONDS);
                        } catch (Exception e) {
                            hasError = true;
                            logBuilder.append("步骤异常：").append(e.getMessage()).append("\n");
                            log.error("停止项目步骤失败, projectId={}, step={}", project.getId(), name, e);
                        }
                    }
                } else if (type == 5) {
                    // 端口释放模式：按端口查 PID 并终止进程
                    Integer portObj = step.get("port") instanceof Number ? ((Number) step.get("port")).intValue() : null;
                    int port = portObj != null ? portObj : 0;
                    if (port > 0) {
                        logBuilder.append("[").append(name).append("] 端口释放：").append(port).append("\n");
                        boolean killed = stopByPort(port, os, project.getId(), name);
                        if (!killed) {
                            hasError = true;
                            logBuilder.append("[").append(name).append("] 端口 ").append(port).append(" 释放失败\n");
                        }
                    } else {
                        hasError = true;
                        logBuilder.append("[").append(name).append("] 端口号未配置\n");
                    }
                } else {
                    String execFile = step.get("execFile") != null ? step.get("execFile").toString() : "";
                    if (execFile.isBlank() && step.get("command") != null) {
                        execFile = step.get("command").toString();
                    }
                    if (!execFile.isBlank()) {
                        File fullFile = new File(stepWorkDir, execFile);
                        String fullPath = fullFile.exists() ? fullFile.getAbsolutePath() : execFile;
                        logBuilder.append("[").append(name).append("] ").append(fullPath).append("\n");
                        try {
                            ProcessBuilder pb = createProcessBuilder(fullPath, os);
                            pb.directory(stepWorkDir);
                            pb.redirectErrorStream(true);
                            Process proc = pb.start();
                            captureProcessOutput(project.getId(), proc, name, true);
                            proc.waitFor(10, java.util.concurrent.TimeUnit.SECONDS);
                        } catch (Exception e) {
                            hasError = true;
                            logBuilder.append("步骤异常：").append(e.getMessage()).append("\n");
                            log.error("停止项目步骤失败, projectId={}, step={}", project.getId(), name, e);
                        }
                    }
                }
            }

            if (hasError) {
                log.warn("停止项目执行步骤出现错误, projectId={}, log={}", project.getId(), logBuilder);
            }
        }

        // 杀进程兜底
        List<Process> processes = processMap.remove(project.getId());
        boolean allKilled = true;
        if (processes != null && !processes.isEmpty()) {
            log.info("停止项目进程兜底, projectId={}, 缓存进程数={}", project.getId(), processes.size());
            for (Process process : processes) {
                if (process.isAlive()) {
                    boolean killed;
                    if (os.contains("win")) {
                        killed = killByPid(process.pid());
                    } else {
                        process.destroy();
                        try {
                            if (!process.waitFor(5, java.util.concurrent.TimeUnit.SECONDS)) {
                                process.destroyForcibly();
                            }
                            killed = true;
                        } catch (InterruptedException e) {
                            process.destroyForcibly();
                            killed = true;
                            Thread.currentThread().interrupt();
                        }
                    }
                    if (!killed) {
                        allKilled = false;
                    }
                }
            }
        } else {
            log.info("停止项目进程兜底, projectId={}, processMap中无缓存进程", project.getId());
        }

        if (!allKilled && project.getLastPid() != null) {
            log.info("停止项目尝试通过lastPid兜底, projectId={}, lastPid={}", project.getId(), project.getLastPid());
            allKilled = killByPid(project.getLastPid());
        }

        // 结果判断：如果有启动的进程，必须全部杀掉才算成功；纯脚本停止场景，脚本执行了即可
        boolean hasStartupProcesses = processes != null && !processes.isEmpty();
        boolean hasLastPid = project.getLastPid() != null;
        boolean success;
        String message;
        if (hasStartupProcesses || hasLastPid) {
            success = allKilled;
            message = allKilled ? "项目已停止" : "部分进程未能停止，请检查任务管理器";
        } else {
            success = !steps.isEmpty();
            message = !steps.isEmpty() ? "停止脚本已执行" : "未找到运行中的进程";
        }
        result.put("success", success);
        result.put("message", message);
        return;
    }

    private boolean killByPid(long pid) {
        try {
            String os = System.getProperty("os.name").toLowerCase();
            ProcessBuilder pb;
            if (os.contains("win")) {
                // /T 级联终止该进程及其所有子进程，/F 强制终止
                pb = new ProcessBuilder("taskkill", "/PID", String.valueOf(pid), "/T", "/F");
            } else {
                pb = new ProcessBuilder("kill", "-9", String.valueOf(pid));
            }
            Process p = pb.start();
            boolean finished = p.waitFor(3, java.util.concurrent.TimeUnit.SECONDS);
            if (!finished) {
                p.destroyForcibly();
                log.warn("杀进程命令超时, pid={}", pid);
                return false;
            }
            int exitCode = p.exitValue();
            boolean success = exitCode == 0;
            if (!success) {
                log.warn("杀进程命令执行失败, pid={}, exitCode={}", pid, exitCode);
            } else {
                log.info("杀进程成功, pid={}", pid);
            }
            return success;
        } catch (Exception e) {
            log.error("通过PID杀进程异常, pid={}", pid, e);
            return false;
        }
    }

    /**
     * 按端口查找并终止占用该端口的进程，并将操作记录写入项目日志
     *
     * @param port      端口号
     * @param os        操作系统名称（小写）
     * @param projectId 项目ID
     * @param stepName  步骤名称
     * @return 是否成功终止
     */
    private boolean stopByPort(int port, String os, Long projectId, String stepName) {
        File logFile = getLogFile(projectId);
        String timestamp = java.time.LocalDateTime.now().toString();
        try (PrintWriter logWriter = new PrintWriter(new OutputStreamWriter(new FileOutputStream(logFile, true), StandardCharsets.UTF_8), true)) {
            logWriter.println("[" + timestamp + "] [" + stepName + "] 端口释放：" + port);

            if (os.contains("win")) {
                // Windows: netstat -ano | findstr :端口 提取 PID，再 taskkill /F /PID
                ProcessBuilder findPb = new ProcessBuilder("cmd", "/c", "netstat -ano | findstr :" + port);
                Process findProc = findPb.start();
                String output = new String(findProc.getInputStream().readAllBytes(), StandardCharsets.UTF_8);
                boolean findFinished = findProc.waitFor(3, java.util.concurrent.TimeUnit.SECONDS);
                if (!findFinished) {
                    findProc.destroyForcibly();
                    logWriter.println("[" + java.time.LocalDateTime.now() + "] [" + stepName + "] 查端口进程超时");
                    log.warn("查端口进程超时, port={}", port);
                    return false;
                }
                Long pid = parsePidFromNetstat(output);
                if (pid == null) {
                    logWriter.println("[" + java.time.LocalDateTime.now() + "] [" + stepName + "] 端口未被占用");
                    log.info("端口 {} 未被占用", port);
                    return true; // 端口没被占用，视为成功
                }
                logWriter.println("[" + java.time.LocalDateTime.now() + "] [" + stepName + "] 查找到进程 PID: " + pid);
                log.info("查找到端口 {} 对应进程, pid={}", port, pid);
                boolean killed = killByPid(pid);
                logWriter.println("[" + java.time.LocalDateTime.now() + "] [" + stepName + "] 进程终止" + (killed ? "成功" : "失败"));
                return killed;
            } else {
                // Linux/Mac: lsof 查 PID，再 kill -9
                ProcessBuilder pb = new ProcessBuilder("sh", "-c",
                        "pid=$(lsof -ti:" + port + ") && kill -9 $pid");
                Process p = pb.start();
                boolean finished = p.waitFor(5, java.util.concurrent.TimeUnit.SECONDS);
                if (!finished) {
                    p.destroyForcibly();
                    logWriter.println("[" + java.time.LocalDateTime.now() + "] [" + stepName + "] Linux/Mac 端口释放超时");
                    log.warn("Linux/Mac 端口释放超时, port={}", port);
                    return false;
                }
                int exitCode = p.exitValue();
                boolean success = exitCode == 0;
                logWriter.println("[" + java.time.LocalDateTime.now() + "] [" + stepName + "] 端口释放" + (success ? "成功" : "失败") + ", exitCode=" + exitCode);
                if (success) {
                    log.info("端口 {} 释放成功", port);
                } else {
                    log.warn("端口 {} 释放失败, exitCode={}", port, exitCode);
                }
                return success;
            }
        } catch (Exception e) {
            log.error("按端口停止进程异常, port={}", port, e);
            return false;
        }
    }

    /**
     * 从 netstat 输出中解析 PID（最后一列）
     *
     * @param output netstat 命令输出
     * @return PID，未找到返回 null
     */
    private Long parsePidFromNetstat(String output) {
        if (output == null || output.isBlank()) {
            return null;
        }
        for (String line : output.split("\n")) {
            line = line.trim();
            if (line.isEmpty()) {
                continue;
            }
            String[] parts = line.split("\\s+");
            if (parts.length >= 5) {
                try {
                    return Long.parseLong(parts[parts.length - 1]);
                } catch (NumberFormatException e) {
                    // 继续尝试下一行
                }
            }
        }
        return null;
    }

    /**
     * 创建 ProcessBuilder，自动处理 Windows UTF-8 编码和全局环境变量
     *
     * @param command 命令字符串
     * @param os      操作系统名称（小写）
     * @return ProcessBuilder 实例
     */
    private ProcessBuilder createProcessBuilder(String command, String os) {
        ProcessBuilder pb;
        if (os.contains("win")) {
            // Windows 下包装命令以设置 UTF-8 代码页
            List<String> cmdList = new ArrayList<>();
            cmdList.add("cmd");
            cmdList.add("/c");
            cmdList.add("chcp 65001 >nul && " + command);
            pb = new ProcessBuilder(cmdList);
        } else {
            pb = new ProcessBuilder(parseCommand(command));
        }
        // 设置环境变量，强制子进程输出 UTF-8
        Map<String, String> env = pb.environment();
        env.put("JAVA_TOOL_OPTIONS", "-Dfile.encoding=UTF-8");
        env.put("PYTHONIOENCODING", "utf-8");
        return pb;
    }

    /**
     * 获取项目日志文件
     *
     * @param projectId 项目ID
     * @return 日志文件
     */
    public File getLogFile(Long projectId) {
        File dir = new File(LOG_BASE_DIR + "/" + projectId);
        if (!dir.exists()) {
            dir.mkdirs();
        }
        return new File(dir, "run.log");
    }

    /**
     * 清空项目日志文件
     *
     * @param projectId 项目ID
     */
    public void clearLogFile(Long projectId) {
        File logFile = getLogFile(projectId);
        if (logFile.exists()) {
            try (PrintWriter writer = new PrintWriter(new OutputStreamWriter(new FileOutputStream(logFile, false), StandardCharsets.UTF_8))) {
                writer.print("");
            } catch (IOException e) {
                log.error("清空项目日志失败, projectId={}", projectId, e);
            }
        }
    }

    /**
     * 采集进程输出并写入日志文件
     *
     * @param projectId 项目ID
     * @param process   进程对象
     * @param stepName  步骤名称
     * @param isStop    是否为停止操作
     */
    private void captureProcessOutput(Long projectId, Process process, String stepName, boolean isStop) {
        logExecutor.execute(() -> {
            File logFile = getLogFile(projectId);
            try (BufferedReader reader = new BufferedReader(new InputStreamReader(process.getInputStream(), StandardCharsets.UTF_8));
                 PrintWriter writer = new PrintWriter(new OutputStreamWriter(new FileOutputStream(logFile, true), StandardCharsets.UTF_8), true)) {
                writer.println("[" + java.time.LocalDateTime.now() + "] [" + (isStop ? "停止" : "启动") + "] 开始输出:");
                String line;
                while (process.isAlive() && (line = reader.readLine()) != null) {
                    writer.println(line);
                }
                // 进程退出时，如果被外部停止，则显示[停止]
                boolean wasStopped = stoppingMap.getOrDefault(projectId, false);
                String actionLabel = wasStopped ? "停止" : (isStop ? "停止" : "启动");
                String endLabel = wasStopped ? "进程已停止" : (isStop ? "进程已停止" : "进程已结束");
                writer.println("[" + java.time.LocalDateTime.now() + "] [" + actionLabel + "] " + endLabel);
            } catch (IOException e) {
                log.error("采集进程日志失败, projectId={}", projectId, e);
            }
        });
    }

    private java.util.List<Map<String, Object>> parseSteps(String stepsJson) {
        if (stepsJson == null || stepsJson.isBlank()) {
            return new ArrayList<>();
        }
        try {
            com.fasterxml.jackson.databind.ObjectMapper mapper = new com.fasterxml.jackson.databind.ObjectMapper();
            return mapper.readValue(stepsJson, new com.fasterxml.jackson.core.type.TypeReference<List<Map<String, Object>>>() {});
        } catch (Exception e) {
            log.warn("解析启动步骤 JSON 失败: {}", stepsJson);
            return new ArrayList<>();
        }
    }

    private java.util.List<Map<String, Object>> getDefaultSteps(String language, String localPath) {
        List<Map<String, Object>> steps = new ArrayList<>();
        Map<String, Object> step = new java.util.HashMap<>();
        step.put("name", "服务");
        step.put("sort", 1);
        step.put("autoRun", true);

        if (language == null) {
            step.put("command", "");
        } else {
            String lang = language.toLowerCase();
            switch (lang) {
                case "java":
                    // 尝试查找 target 目录下的 jar
                    step.put("command", "java -jar target/*.jar");
                    break;
                case "node.js":
                case "nodejs":
                case "vue":
                case "react":
                    step.put("command", "npm run dev");
                    break;
                case "python":
                    step.put("command", "python app.py");
                    break;
                case "go":
                    step.put("command", "go run main.go");
                    break;
                default:
                    step.put("command", "");
            }
        }
        steps.add(step);
        return steps;
    }

    private List<String> parseCommand(String command) {
        // 简单按空格分割（不支持引号内空格，后续可优化）
        return java.util.Arrays.asList(command.split(" "));
    }
}
