package com.smart.platform.workshop.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.smart.platform.workshop.domain.entity.CreativeWork;
import com.smart.platform.workshop.dto.CreativeWorkDTO;
import com.smart.platform.workshop.dto.CreativeWorkQueryDTO;

import java.util.List;

/**
 * 创意工具 Service 接口
 * <p>
 * 定义创意工坊核心业务逻辑契约。
 * </p>
 *
 * @module 创意工坊模块
 * @author Smart Platform Team
 * @since 1.0.0
 */
public interface CreativeWorkService extends IService<CreativeWork> {

    /**
     * 分页查询创意工具列表
     *
     * @param queryDTO 查询条件
     * @return 分页结果
     */
    Page<CreativeWork> queryPage(CreativeWorkQueryDTO queryDTO);

    /**
     * 查询所有启用的创意工具（卡片展示用）
     *
     * @return 启用的创意工具列表
     */
    List<CreativeWork> listEnabled();

    /**
     * 新增创意工具
     *
     * @param dto 创意工具信息
     * @return 新记录ID
     */
    Long saveWork(CreativeWorkDTO dto);

    /**
     * 更新创意工具
     *
     * @param dto 创意工具信息
     */
    void updateWork(CreativeWorkDTO dto);
}
