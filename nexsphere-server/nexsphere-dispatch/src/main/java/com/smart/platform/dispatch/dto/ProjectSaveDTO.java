/**
 * @module 调度中心模块
 * @fileName ProjectSaveDTO
 * @desc 项目新增/编辑数据传输对象
 * @author Smart Platform Team
 * @createTime 2026-06-21
 */
package com.smart.platform.dispatch.dto;

import lombok.Data;

import java.io.Serializable;

/**
 * 项目保存/更新请求参数
 * <p>
 * 新增与编辑共用此 DTO，编辑时由前端传递 id 字段。
 * </p>
 */
@Data
public class ProjectSaveDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 项目ID（编辑时必填，新增时为空）
     */
    private Long id;

    /**
     * 项目名称（必填）
     */
    private String projectName;

    /**
     * 项目代号（必填）
     */
    private String projectCode;

    /**
     * 开发语言（必填）
     */
    private String language;

    /**
     * 项目来源（必填，默认本机）
     */
    private Integer source;

    /**
     * 项目状态
     */
    private Integer status;

    /**
     * 项目规模
     */
    private Integer scale;

    /**
     * 项目在本机中的位置
     */
    private String localPath;

    /**
     * 工具配置 JSON 字符串
     */
    private String toolsJson;

    /**
     * 启动步骤 JSON 字符串
     */
    private String startupStepsJson;

    /**
     * 停止步骤 JSON 字符串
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
     * 验证状态（0-未验证 1-验证通过 2-验证失败）
     * <p>运行配置页面保存时传入，项目台账编辑时不传</p>
     */
    private Integer verifyStatus;
}
