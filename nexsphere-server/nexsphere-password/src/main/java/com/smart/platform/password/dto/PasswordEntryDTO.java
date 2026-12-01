package com.smart.platform.password.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/**
 * 密码条目 DTO
 * <p>
 * 用于新增/编辑密码条目的数据传输对象。
 * </p>
 *
 * @module 帕斯沃德模块
 * @author Smart Platform Team
 * @since 1.0.0
 */
@Data
public class PasswordEntryDTO {

    /** 主键ID（编辑时必传） */
    private Long id;

    /** 应用/网站名称 */
    @NotBlank(message = "应用名称不能为空")
    private String appName;

    /** 应用/网站地址 */
    private String appUrl;

    /** 登录账号 */
    @NotBlank(message = "登录账号不能为空")
    private String loginAccount;

    /** 登录密码（前端 AES 加密后的密文） */
    @NotBlank(message = "登录密码不能为空")
    private String loginPassword;

    /** 密码提示 */
    private String passwordHint;

    /** 账号状态：1-在用，2-失效，3-密码过期，4-停用 */
    private Integer status;

    /** 备注 */
    private String remark;

    /** 排序权重 */
    private Integer sort;
}
