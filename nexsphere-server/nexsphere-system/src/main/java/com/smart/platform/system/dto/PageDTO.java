package com.smart.platform.system.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import lombok.Data;

/**
 * 通用分页查询参数基类
 * <p>
 * 所有列表查询接口的入参 DTO 建议继承此类，提供统一的分页参数规范。
 * 配合 MyBatis Plus 分页插件使用，自动完成物理分页。
 * </p>
 *
 * @author Smart Platform Team
 * @since 1.0.0
 */
@Data
public class PageDTO {

    /**
     * 当前页码（从1开始）
     */
    @Min(value = 1, message = "页码不能小于1")
    private Integer pageNum = 1;

    /**
     * 每页条数
     * <p>限制最大100条，防止恶意构造大页码导致内存/性能问题</p>
     */
    @Min(value = 1, message = "每页条数不能小于1")
    @Max(value = 100, message = "每页条数不能超过100")
    private Integer pageSize = 20;

    /**
     * 获取 MyBatis Plus 分页查询的起始偏移量
     *
     * @return 偏移量（从0开始）
     */
    public long getOffset() {
        return (long) (pageNum - 1) * pageSize;
    }
}
