package com.smart.platform.password.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.smart.platform.password.domain.entity.PasswordEntry;
import com.smart.platform.password.dto.PasswordEntryDTO;
import com.smart.platform.password.dto.PasswordEntryQueryDTO;
import com.smart.platform.password.mapper.PasswordEntryMapper;
import com.smart.platform.password.service.PasswordEntryService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 密码条目 Service 实现类
 *
 * @module 帕斯沃德模块
 * @author Smart Platform Team
 * @since 1.0.0
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class PasswordEntryServiceImpl extends ServiceImpl<PasswordEntryMapper, PasswordEntry> implements PasswordEntryService {

    /**
     * 分页查询密码条目列表
     * <p>
     * 支持按关键词模糊匹配应用名称、地址、登录账号，按状态筛选。
     * 注意：查询结果中密码字段不做特殊处理，由 Controller 层统一脱敏。
     * </p>
     */
    @Override
    public Page<PasswordEntry> queryPage(PasswordEntryQueryDTO queryDTO) {
        LambdaQueryWrapper<PasswordEntry> wrapper = new LambdaQueryWrapper<>();

        // 关键词模糊匹配：应用名称、地址、登录账号
        if (queryDTO.getKeyword() != null && !queryDTO.getKeyword().isBlank()) {
            String kw = queryDTO.getKeyword();
            wrapper.and(w -> w
                    .like(PasswordEntry::getAppName, kw)
                    .or().like(PasswordEntry::getAppUrl, kw)
                    .or().like(PasswordEntry::getLoginAccount, kw)
            );
        }

        // 状态筛选
        wrapper.eq(queryDTO.getStatus() != null, PasswordEntry::getStatus, queryDTO.getStatus());
        wrapper.orderByAsc(PasswordEntry::getSort).orderByDesc(PasswordEntry::getCreateTime);

        Page<PasswordEntry> page = new Page<>(queryDTO.getPageNum(), queryDTO.getPageSize());
        return baseMapper.selectPage(page, wrapper);
    }

    /**
     * 新增密码条目
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long saveEntry(PasswordEntryDTO dto) {
        PasswordEntry entry = new PasswordEntry();
        BeanUtils.copyProperties(dto, entry);
        if (entry.getStatus() == null) {
            entry.setStatus(1);
        }
        if (entry.getSort() == null) {
            entry.setSort(0);
        }
        baseMapper.insert(entry);
        log.info("[密码条目新增] appName={}, id={}", entry.getAppName(), entry.getId());
        return entry.getId();
    }

    /**
     * 更新密码条目
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateEntry(PasswordEntryDTO dto) {
        PasswordEntry entry = new PasswordEntry();
        BeanUtils.copyProperties(dto, entry);
        baseMapper.updateById(entry);
        log.info("[密码条目更新] id={}", entry.getId());
    }
}
