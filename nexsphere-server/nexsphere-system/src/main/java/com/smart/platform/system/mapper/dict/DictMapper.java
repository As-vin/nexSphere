package com.smart.platform.system.mapper.dict;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.smart.platform.system.domain.entity.dict.Dict;
import org.apache.ibatis.annotations.Mapper;

/**
 * 字典 Mapper 接口
 *
 * @author Smart Platform Team
 * @since 1.0.0
 */
@Mapper
public interface DictMapper extends BaseMapper<Dict> {
}
