/**
 * @module 调度中心模块
 * @fileName Project
 * @desc 项目档案实体，对应数据库 sp_project 表，存储本地项目基础信息、架构配置与运行状态
 * @author Smart Platform Team
 * @createTime 2026-06-21
 */
package com.smart.platform.dispatch.domain.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.smart.platform.system.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 项目档案实体
 * <p>
 * 统一管理本地项目的生命周期信息，包括基础档案、架构配置、工具路径、启动步骤及运行状态。
 * 通过 tools_json 和 steps_json 存储可变长度的配置数组，避免频繁 DDL 变更。
 * </p>
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("sp_project")
public class Project extends BaseEntity {

    private static final long serialVersionUID = 1L;

    /**
     * 项目名称
     */
    private String projectName;

    /**
     * 项目代号（业务唯一标识）
     */
    private String projectCode;

    /**
     * 开发语言（字典 project_language）
     * <p>如：Java、Python、C++、Node.js、Go</p>
     */
    private String language;

    /**
     * 项目来源（字典 project_source）
     * <p>1-gitlab 2-gitee 3-自研 4-本机 5-公司 6-其他</p>
     */
    private Integer source;

    /**
     * 项目状态（字典 project_status）
     * <p>1-待开发 2-开发中 3-已上线 4-维护中 5-已归档</p>
     */
    private Integer status;

    /**
     * 项目规模（字典 project_scale）
     * <p>1-微小 2-小 3-中 4-大 5-特大</p>
     */
    private Integer scale;

    /**
     * 项目在本机中的位置
     */
    private String localPath;

    /**
     * 工具配置 JSON
     * <p>格式：[{name, path, version, remark}]</p>
     */
    private String toolsJson;

    /**
     * 启动步骤 JSON
     * <p>格式：[{name, type, path, commands, execFile, dockerCmd, purpose, autoRun}]</p>
     */
    private String startupStepsJson;

    /**
     * 停止步骤 JSON
     * <p>格式：[{name, type, path, commands, execFile, dockerCmd, purpose, autoRun}]</p>
     */
    private String stopStepsJson;

    /**
     * 项目简介（100字以内）
     */
    private String description;

    /**
     * 访问地址
     */
    private String accessUrl;

    /**
     * README 富文本（核心功能、技术栈、启动说明）
     */
    private String readme;

    /**
     * 备注
     */
    private String remark;

    /**
     * 验证状态
     * <p>0-未验证 1-验证通过 2-验证失败</p>
     */
    private Integer verifyStatus;

    /**
     * 验证失败原因
     */
    private String verifyMsg;

    /** Persisted technical profile detected from the project directory. */
    private String analysisJson;

    /**
     * 运行状态
     * <p>0-未运行 1-运行中 2-启动中 3-停止中</p>
     */
    private Integer runStatus;

    /**
     * 最后启动的进程 PID
     */
    private Long lastPid;

    /**
     * 最后启动时间
     */
    private java.time.LocalDateTime lastStartTime;

    /**
     * 最后停止时间
     */
    private java.time.LocalDateTime lastStopTime;
}
