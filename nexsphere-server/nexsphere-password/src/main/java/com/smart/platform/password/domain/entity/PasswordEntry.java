package com.smart.platform.password.domain.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.smart.platform.system.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 密码条目实体
 * <p>
 * 存储各网站/应用的账号密码信息，密码字段存储前端 AES 加密后的密文。
 * </p>
 * <p><b>数据库表：</b>{@code sp_password_entry}</p>
 *
 * @module 帕斯沃德模块
 * @author Smart Platform Team
 * @since 1.0.0
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("sp_password_entry")
public class PasswordEntry extends BaseEntity {

    private static final long serialVersionUID = 1L;

    /** 应用/网站名称 */
    private String appName;

    /** 应用/网站地址 */
    private String appUrl;

    /** 登录账号 */
    private String loginAccount;

    /** 登录密码（前端 AES 加密后的密文，后端不存储明文） */
    private String loginPassword;

    /** 密码提示（可选，帮助用户回忆密码） */
    private String passwordHint;

    /** 账号状态：1-在用，2-失效，3-密码过期，4-停用 */
    private Integer status;

    /** 备注 */
    private String remark;

    /** 排序权重 */
    private Integer sort;
}
