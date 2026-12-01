/**
 * @module 调度中心模块
 * @fileName ProjectQueryDTO
 * @desc 项目档案查询条件传输对象
 * @author Smart Platform Team
 * @createTime 2026-06-21
 */
package com.smart.platform.dispatch.dto;

import com.smart.platform.system.dto.PageDTO;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 项目档案分页查询条件
 * <p>
 * 支持按项目名称/代号模糊查询、按开发语言/项目状态/运行状态筛选。
 * </p>
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class ProjectQueryDTO extends PageDTO {

    private static final long serialVersionUID = 1L;

    /**
     * 项目名称或代号（模糊匹配）
     */
    private String keyword;

    /**
     * 开发语言
     */
    private String language;

    /**
     * 项目来源
     */
    private Integer source;

    /**
     * 运行状态
     */
    private Integer runStatus;
    /**
     * 验证状态
     */
    private Integer verifyStatus;
}
