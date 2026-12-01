package com.smart.platform.workshop.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.smart.platform.system.result.Result;
import com.smart.platform.workshop.domain.entity.CreativeWork;
import com.smart.platform.workshop.dto.CreativeWorkDTO;
import com.smart.platform.workshop.dto.CreativeWorkQueryDTO;
import com.smart.platform.workshop.service.CreativeWorkService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 创意工坊 Controller
 * <p>
 * 提供创意工具的增删改查接口。
 * </p>
 *
 * @module 创意工坊模块
 * @api {GET} /api/v1/workshop/list 查询所有启用的创意工具
 * @apiName getWorkshopList
 * @apiGroup 创意工坊模块
 * @author Smart Platform Team
 * @since 1.0.0
 */
@Slf4j
@RestController
@RequestMapping("/api/v1/workshop")
@RequiredArgsConstructor
public class WorkshopController {

    private final CreativeWorkService creativeWorkService;

    /**
     * 查询所有启用的创意工具（卡片展示用）
     *
     * @return 启用的创意工具列表
     */
    @GetMapping("/list")
    public Result<List<CreativeWork>> list() {
        log.info("[WorkshopController] 查询所有启用的创意工具");
        List<CreativeWork> list = creativeWorkService.listEnabled();
        return Result.success(list);
    }

    /**
     * 分页查询创意工具列表
     *
     * @param queryDTO 查询条件
     * @return 分页结果
     */
    @GetMapping("/page")
    public Result<Page<CreativeWork>> page(CreativeWorkQueryDTO queryDTO) {
        log.info("[WorkshopController] 分页查询创意工具，参数：{}", queryDTO);
        Page<CreativeWork> pageResult = creativeWorkService.queryPage(queryDTO);
        return Result.success(pageResult);
    }

    /**
     * 根据ID查询创意工具详情
     *
     * @param id 创意工具ID
     * @return 创意工具详情
     */
    @GetMapping("/detail/{id}")
    public Result<CreativeWork> detail(@PathVariable Long id) {
        log.info("[WorkshopController] 查询创意工具详情，id={}", id);
        CreativeWork work = creativeWorkService.getById(id);
        return Result.success(work);
    }

    /**
     * 新增创意工具
     *
     * @param dto 创意工具信息
     * @return 新记录ID
     */
    @PostMapping("/save")
    public Result<Long> save(@Valid @RequestBody CreativeWorkDTO dto) {
        log.info("[WorkshopController] 新增创意工具，title={}", dto.getTitle());
        Long id = creativeWorkService.saveWork(dto);
        return Result.success(id);
    }

    /**
     * 更新创意工具
     *
     * @param dto 创意工具信息
     * @return 操作结果
     */
    @PostMapping("/update")
    public Result<Void> update(@Valid @RequestBody CreativeWorkDTO dto) {
        log.info("[WorkshopController] 更新创意工具，id={}", dto.getId());
        creativeWorkService.updateWork(dto);
        return Result.success();
    }

    /**
     * 删除创意工具（逻辑删除）
     *
     * @param id 创意工具ID
     * @return 操作结果
     */
    @PostMapping("/delete/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        log.info("[WorkshopController] 删除创意工具，id={}", id);
        creativeWorkService.removeById(id);
        return Result.success();
    }
}
