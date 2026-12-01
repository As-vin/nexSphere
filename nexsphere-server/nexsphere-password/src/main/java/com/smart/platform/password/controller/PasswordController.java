package com.smart.platform.password.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.smart.platform.system.result.Result;
import com.smart.platform.password.domain.entity.PasswordEntry;
import com.smart.platform.password.dto.PasswordEntryDTO;
import com.smart.platform.password.dto.PasswordEntryQueryDTO;
import com.smart.platform.password.service.PasswordEntryService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 帕斯沃德密码管理 Controller
 * <p>
 * 提供密码条目的增删改查接口。
 * 安全策略：所有查询接口返回时将密码字段替换为 "******"，不暴露明文密码。
 * </p>
 *
 * @module 帕斯沃德模块
 * @api {GET} /api/v1/password/page 分页查询密码条目
 * @apiName getPasswordPage
 * @apiGroup 帕斯沃德模块
 * @author Smart Platform Team
 * @since 1.0.0
 */
@Slf4j
@RestController
@RequestMapping("/api/v1/password")
@RequiredArgsConstructor
public class PasswordController {

    private final PasswordEntryService passwordEntryService;

    /** 密码脱敏占位符 */
    private static final String PASSWORD_MASK = "******";

    /**
     * 分页查询密码条目列表
     *
     * @param queryDTO 查询条件
     * @return 分页密码列表（密码已脱敏）
     */
    @GetMapping("/page")
    public Result<Page<PasswordEntry>> page(PasswordEntryQueryDTO queryDTO) {
        log.info("[PasswordController] 分页查询密码条目，参数：{}", queryDTO);
        Page<PasswordEntry> pageResult = passwordEntryService.queryPage(queryDTO);
        pageResult.getRecords().forEach(this::maskPassword);
        return Result.success(pageResult);
    }

    /**
     * 查询全部密码条目（不分页，用于导出等场景）
     *
     * @return 密码列表（密码已脱敏）
     */
    @GetMapping("/list")
    public Result<List<PasswordEntry>> list() {
        log.info("[PasswordController] 查询全部密码条目");
        List<PasswordEntry> list = passwordEntryService.list();
        list.forEach(this::maskPassword);
        return Result.success(list);
    }

    /**
     * 根据ID查询密码条目详情
     *
     * @param id 密码条目ID
     * @return 密码条目详情（密码已脱敏）
     */
    @GetMapping("/detail/{id}")
    public Result<PasswordEntry> detail(@PathVariable Long id) {
        log.info("[PasswordController] 查询密码条目详情，id={}", id);
        PasswordEntry entry = passwordEntryService.getById(id);
        if (entry != null) {
            maskPassword(entry);
        }
        return Result.success(entry);
    }

    /**
     * 新增密码条目
     *
     * @param dto 密码条目信息（密码为前端 AES 加密后的密文）
     * @return 新记录ID
     */
    @PostMapping("/save")
    public Result<Long> save(@Valid @RequestBody PasswordEntryDTO dto) {
        log.info("[PasswordController] 新增密码条目，appName={}", dto.getAppName());
        Long id = passwordEntryService.saveEntry(dto);
        return Result.success(id);
    }

    /**
     * 更新密码条目
     *
     * @param dto 密码条目信息
     * @return 操作结果
     */
    @PostMapping("/update")
    public Result<Void> update(@Valid @RequestBody PasswordEntryDTO dto) {
        log.info("[PasswordController] 更新密码条目，id={}", dto.getId());
        passwordEntryService.updateEntry(dto);
        return Result.success();
    }

    /**
     * 删除密码条目（逻辑删除）
     *
     * @param id 密码条目ID
     * @return 操作结果
     */
    @PostMapping("/delete/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        log.info("[PasswordController] 删除密码条目，id={}", id);
        passwordEntryService.removeById(id);
        return Result.success();
    }

    /**
     * 批量删除密码条目
     *
     * @param ids ID列表
     * @return 操作结果
     */
    @PostMapping("/batch-delete")
    public Result<Void> batchDelete(@RequestBody List<Long> ids) {
        log.info("[PasswordController] 批量删除密码条目，ids={}", ids);
        passwordEntryService.removeByIds(ids);
        return Result.success();
    }

    /**
     * 查看真实密码（需安全验证通过后调用）
     * <p>
     * 返回指定密码条目的真实登录密码（不脱敏），前端需确保在解锁状态下调用。
     * </p>
     *
     * @param id 密码条目ID
     * @return 真实密码字符串
     */
    @GetMapping("/reveal/{id}")
    public Result<String> reveal(@PathVariable Long id) {
        log.info("[PasswordController] 查看真实密码，id={}", id);
        PasswordEntry entry = passwordEntryService.getById(id);
        if (entry == null) {
            return Result.success(null);
        }
        return Result.success(entry.getLoginPassword());
    }

    /**
     * 对密码条目进行密码脱敏处理
     */
    private void maskPassword(PasswordEntry entry) {
        if (entry != null && entry.getLoginPassword() != null) {
            entry.setLoginPassword(PASSWORD_MASK);
        }
    }
}
