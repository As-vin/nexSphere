package com.smart.platform.workshop.domain.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.smart.platform.system.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 创意工具实体
 * <p>
 * 存储创意工坊中的各创意工具/应用信息。
 * </p>
 * <p><b>数据库表：</b>{@code sp_creative_work}</p>
 *
 * @module 创意工坊模块
 * @author Smart Platform Team
 * @since 1.0.0
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("sp_creative_work")
public class CreativeWork extends BaseEntity {

    private static final long serialVersionUID = 1L;

    /** 工具标题 */
    private String title;

    /** 工具简介 */
    private String description;

    /** 工具类型：application-应用工具，html-HTML工具，link-外部链接 */
    private String workType;

    /** 封面图片URL */
    private String coverUrl;

    /** 文件URL（如 HTML 文件地址） */
    private String fileUrl;

    /** 文件名称 */
    private String fileName;

    /** 工具内容（如内嵌 HTML/JSON 等） */
    private String content;

    /** 内置工具标识（如 json-formatter, uuid-generator 等） */
    private String toolKey;

    /** 排序权重 */
    private Integer sort;

    /** 状态：0-禁用，1-启用 */
    private Integer status;
}
