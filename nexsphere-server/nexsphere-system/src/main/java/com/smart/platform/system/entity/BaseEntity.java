package com.smart.platform.system.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 通用实体基类
 * <p>
 * 所有业务实体均应继承此类，提供统一的字段规范：
 * <ul>
 *   <li>主键ID（雪花算法，支持分布式环境）</li>
 *   <li>创建/更新时间（自动填充）</li>
 *   <li>创建/更新人ID（自动填充，需配合MyBatis Plus MetaObjectHandler）</li>
 *   <li>逻辑删除标志（MyBatis Plus自动处理）</li>
 * </ul>
 * </p>
 * <p><b>数据库兼容性说明：</b></p>
 * <p>
 * 字段命名采用下划线风格（如 create_time），通过 MyBatis Plus 的
 * map-underscore-to-camel-case 自动映射为驼峰属性。
 * 该配置在国产数据库（金仓、达梦）中同样适用，无需修改实体代码。
 * </p>
 *
 * @author Smart Platform Team
 * @since 1.0.0
 */
@Data
public class BaseEntity implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 主键ID
     * <p>
     * 使用雪花算法（ASSIGN_ID）生成全局唯一ID。
     * 优势：趋势递增、高性能、无需数据库自增，便于分库分表及国产数据库迁移。
     * </p>
     */
    @TableId(type = IdType.ASSIGN_ID)
    private Long id;

    /**
     * 创建时间
     * <p>插入时自动填充，无需业务代码手动设置</p>
     */
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    /**
     * 更新时间
     * <p>插入和更新时自动填充</p>
     */
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;

    /**
     * 创建人ID
     * <p>插入时自动填充，建议配合登录上下文获取当前操作人</p>
     */
    @TableField(fill = FieldFill.INSERT)
    private Long createUser;

    /**
     * 更新人ID
     * <p>插入和更新时自动填充</p>
     */
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private Long updateUser;

    /**
     * 逻辑删除标志
     * <p>
     * 0-正常（未删除），1-已删除。
     * 由 MyBatis Plus 逻辑删除插件自动处理，查询时自动过滤已删除记录。
     * 相比物理删除，可保留数据追溯能力，满足审计要求。
     * </p>
     */
    @TableLogic
    @TableField(fill = FieldFill.INSERT)
    private Integer deleted;
}
