/**
 * @module 调度中心模块
 * @fileName ProjectRunRecord
 * @desc 项目运行记录实体，对应数据库 sp_project_run_record 表
 * @author Smart Platform Team
 * @createTime 2026-06-21
 */
package com.smart.platform.dispatch.domain.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.smart.platform.system.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 项目运行记录实体
 * <p>
 * 记录每次项目的启动、停止、验证等操作的历史记录，便于审计和故障排查。
 * </p>
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("sp_project_run_record")
public class ProjectRunRecord extends BaseEntity {

    private static final long serialVersionUID = 1L;

    /**
     * 项目ID（关联 sp_project.id）
     */
    private Long projectId;

    /**
     * 操作类型
     * <p>1-启动 2-停止 3-验证</p>
     */
    private Integer action;

    /**
     * 进程PID
     */
    private Long pid;

    /**
     * 结果
     * <p>1-成功 2-失败</p>
     */
    private Integer result;

    /**
     * 结果信息
     */
    private String message;

    /**
     * 启动耗时（毫秒）
     */
    private Integer duration;
}
