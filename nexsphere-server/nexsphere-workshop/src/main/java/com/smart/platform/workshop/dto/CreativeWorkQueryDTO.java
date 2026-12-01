package com.smart.platform.workshop.dto;

import com.smart.platform.system.dto.PageDTO;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 创意工具查询 DTO
 * <p>
 * 继承 {@link PageDTO} 获取分页参数，添加创意工具业务查询条件。
 * </p>
 *
 * @module 创意工坊模块
 * @author Smart Platform Team
 * @since 1.0.0
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class CreativeWorkQueryDTO extends PageDTO {

    /** 关键词（模糊匹配标题、简介） */
    private String keyword;

    /** 工具类型 */
    private String workType;
}
