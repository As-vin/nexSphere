/**
 * @module 调度中心模块
 * @fileName AttachmentService
 * @desc 通用附件业务逻辑接口
 * @author Smart Platform Team
 * @createTime 2026-06-23
 */
package com.smart.platform.dispatch.service;

import com.smart.platform.dispatch.domain.entity.Attachment;

import java.util.List;

/**
 * 通用附件 Service 接口
 * <p>
 * 支持任意业务模块的附件上传、下载、查询、删除。
 * 通过 bizId + bizType 关联业务对象，存储策略支持数据库/本地/OSS/MinIO。
 * </p>
 */
public interface AttachmentService {

    /**
     * 根据业务ID和业务类型查询附件列表（不含二进制数据）
     *
     * @param bizId   业务ID
     * @param bizType 业务类型
     * @return 附件列表
     */
    List<Attachment> listByBiz(Long bizId, String bizType);

    /**
     * 根据ID查询附件详情（含二进制数据）
     *
     * @param id 附件ID
     * @return 附件详情
     */
    Attachment getById(Long id);

    /**
     * 保存附件
     *
     * @param attachment 附件信息
     * @return 附件ID
     */
    Long saveAttachment(Attachment attachment);

    /**
     * 删除附件（逻辑删除）
     *
     * @param id 附件ID
     */
    void deleteAttachment(Long id);
}
