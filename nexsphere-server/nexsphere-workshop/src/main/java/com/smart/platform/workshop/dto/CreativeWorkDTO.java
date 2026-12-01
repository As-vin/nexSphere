package com.smart.platform.workshop.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/**
 * 创意工具 DTO
 * <p>
 * 用于新增/编辑创意工具的数据传输对象。
 * </p>
 *
 * @module 创意工坊模块
 * @author Smart Platform Team
 * @since 1.0.0
 */
@Data
public class CreativeWorkDTO {

    /** 主键ID（编辑时必传） */
    private Long id;

    /** 工具标题 */
    @NotBlank(message = "工具标题不能为空")
    private String title;

    /** 工具简介 */
    private String description;

    /** 工具类型：application-应用工具，html-HTML工具，link-外部链接 */
    @NotBlank(message = "工具类型不能为空")
    private String workType;

    /** 封面图片URL */
    private String coverUrl;

    /** 文件URL */
    private String fileUrl;

    /** 文件名称 */
    private String fileName;

    /** 工具内容 */
    private String content;

    /** 内置工具标识 */
    private String toolKey;

    /** 排序权重 */
    private Integer sort;

    /** 状态：0-禁用，1-启用 */
    private Integer status;
}
