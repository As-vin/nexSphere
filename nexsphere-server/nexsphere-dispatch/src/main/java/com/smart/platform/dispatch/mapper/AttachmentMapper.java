/**
 * @module 调度中心模块
 * @fileName AttachmentMapper
 * @desc 通用附件数据访问层
 * @author Smart Platform Team
 * @createTime 2026-06-23
 */
package com.smart.platform.dispatch.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.smart.platform.dispatch.domain.entity.Attachment;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * 通用附件 Mapper 接口
 * <p>
 * 继承 MyBatis Plus 的 {@link BaseMapper}，自动获得单表 CRUD、分页、逻辑删除能力。
 * </p>
 */
@Mapper
public interface AttachmentMapper extends BaseMapper<Attachment> {

    /**
     * 根据业务ID和业务类型查询附件列表（不含二进制数据）
     *
     * @param bizId   业务ID
     * @param bizType 业务类型
     * @return 附件列表
     */
    @Select("SELECT id, biz_id, biz_type, file_name, file_type, file_size, storage_type, bucket_name, object_key, file_path, create_time FROM sp_attachment WHERE biz_id = #{bizId} AND biz_type = #{bizType} AND deleted = 0 ORDER BY create_time DESC")
    List<Attachment> selectByBiz(@Param("bizId") Long bizId, @Param("bizType") String bizType);

    /**
     * 物理删除附件记录
     *
     * @param id 附件ID
     */
    @Delete("DELETE FROM sp_attachment WHERE id = #{id}")
    void deletePhysicalById(@Param("id") Long id);
}
