package com.smart.platform.password.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.smart.platform.password.domain.entity.PasswordEntry;
import com.smart.platform.password.dto.PasswordEntryDTO;
import com.smart.platform.password.dto.PasswordEntryQueryDTO;

/**
 * 密码条目 Service 接口
 * <p>
 * 定义帕斯沃德密码管理核心业务逻辑契约。
 * </p>
 *
 * @module 帕斯沃德模块
 * @author Smart Platform Team
 * @since 1.0.0
 */
public interface PasswordEntryService extends IService<PasswordEntry> {

    /**
     * 分页查询密码条目列表
     *
     * @param queryDTO 查询条件
     * @return 分页结果
     */
    Page<PasswordEntry> queryPage(PasswordEntryQueryDTO queryDTO);

    /**
     * 新增密码条目
     *
     * @param dto 密码条目信息
     * @return 新记录ID
     */
    Long saveEntry(PasswordEntryDTO dto);

    /**
     * 更新密码条目
     *
     * @param dto 密码条目信息
     */
    void updateEntry(PasswordEntryDTO dto);
}
