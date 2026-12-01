package com.smart.platform.password.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.smart.platform.password.domain.entity.PasswordEntry;
import org.apache.ibatis.annotations.Mapper;

/**
 * 密码条目 Mapper
 *
 * @module 帕斯沃德模块
 * @author Smart Platform Team
 * @since 1.0.0
 */
@Mapper
public interface PasswordEntryMapper extends BaseMapper<PasswordEntry> {
}
