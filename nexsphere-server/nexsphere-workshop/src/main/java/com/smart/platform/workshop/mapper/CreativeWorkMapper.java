package com.smart.platform.workshop.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.smart.platform.workshop.domain.entity.CreativeWork;
import org.apache.ibatis.annotations.Mapper;

/**
 * 创意工具 Mapper
 *
 * @module 创意工坊模块
 * @author Smart Platform Team
 * @since 1.0.0
 */
@Mapper
public interface CreativeWorkMapper extends BaseMapper<CreativeWork> {
}
