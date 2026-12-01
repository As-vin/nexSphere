/**
 * @module 调度中心模块
 * @fileName Attachment
 * @desc 通用附件实体，对应数据库 sp_attachment 表
 * @author Smart Platform Team
 * @createTime 2026-06-23
 */
package com.smart.platform.dispatch.domain.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.smart.platform.system.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 通用附件实体
 * <p>
 * 存储系统各业务模块的文件资料，支持数据库/本地磁盘/OSS/MinIO 多种存储方式。
 * 通过 bizId + bizType 关联任意业务对象，便于快速拆卸与替换存储策略。
 * </p>
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("sp_attachment")
public class Attachment extends BaseEntity {

    private static final long serialVersionUID = 1L;

    /**
     * 业务ID（关联各业务表主键）
     */
    private Long bizId;

    /**
     * 业务类型（如 project/member/device 等）
     */
    private String bizType;

    /**
     * 原始文件名
     */
    private String fileName;

    /**
     * 文件类型（MIME Type）
     */
    private String fileType;

    /**
     * 文件大小（字节）
     */
    private Long fileSize;

    /**
     * 文件二进制数据（数据库存储时使用）
     */
    private byte[] fileData;

    /**
     * 存储方式: db-数据库, local-本地磁盘, oss-阿里云OSS, minio-MinIO
     */
    private String storageType;

    /**
     * 桶名称（OSS/MinIO 时使用）
     */
    private String bucketName;

    /**
     * 对象键（OSS/MinIO 时使用）
     */
    private String objectKey;

    /**
     * 文件路径或访问URL（本地/OSS/MinIO 时使用）
     */
    private String filePath;
}
