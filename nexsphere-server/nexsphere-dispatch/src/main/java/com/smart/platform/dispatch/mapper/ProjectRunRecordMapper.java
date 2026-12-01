/**
 * @module 调度中心模块
 * @fileName ProjectRunRecordMapper
 * @desc 项目运行记录数据访问层
 * @author Smart Platform Team
 * @createTime 2026-06-21
 */
package com.smart.platform.dispatch.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.smart.platform.dispatch.domain.entity.ProjectRunRecord;
import org.apache.ibatis.annotations.Mapper;

/**
 * 项目运行记录 Mapper 接口
 */
@Mapper
public interface ProjectRunRecordMapper extends BaseMapper<ProjectRunRecord> {
}
