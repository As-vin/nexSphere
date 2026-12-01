package com.smart.platform.password.dto;

import com.smart.platform.system.dto.PageDTO;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 密码条目查询 DTO
 * <p>
 * 继承 {@link PageDTO} 获取分页参数，添加密码条目业务查询条件。
 * </p>
 *
 * @module 帕斯沃德模块
 * @author Smart Platform Team
 * @since 1.0.0
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class PasswordEntryQueryDTO extends PageDTO {

    /** 关键词（模糊匹配应用名称、地址、登录账号） */
    private String keyword;

    /** 账号状态：1-在用，2-失效，3-密码过期，4-停用 */
    private Integer status;
}
