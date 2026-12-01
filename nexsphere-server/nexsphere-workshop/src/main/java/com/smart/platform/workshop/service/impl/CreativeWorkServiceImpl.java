package com.smart.platform.workshop.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.smart.platform.workshop.domain.entity.CreativeWork;
import com.smart.platform.workshop.dto.CreativeWorkDTO;
import com.smart.platform.workshop.dto.CreativeWorkQueryDTO;
import com.smart.platform.workshop.mapper.CreativeWorkMapper;
import com.smart.platform.workshop.service.CreativeWorkService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * 创意工具 Service 实现类
 *
 * @module 创意工坊模块
 * @author Smart Platform Team
 * @since 1.0.0
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class CreativeWorkServiceImpl extends ServiceImpl<CreativeWorkMapper, CreativeWork> implements CreativeWorkService {

    /**
     * 分页查询创意工具列表
     */
    @Override
    public Page<CreativeWork> queryPage(CreativeWorkQueryDTO queryDTO) {
        LambdaQueryWrapper<CreativeWork> wrapper = new LambdaQueryWrapper<>();

        if (queryDTO.getKeyword() != null && !queryDTO.getKeyword().isBlank()) {
            String kw = queryDTO.getKeyword();
            wrapper.and(w -> w
                    .like(CreativeWork::getTitle, kw)
                    .or().like(CreativeWork::getDescription, kw)
            );
        }

        wrapper.eq(queryDTO.getWorkType() != null && !queryDTO.getWorkType().isBlank(),
                CreativeWork::getWorkType, queryDTO.getWorkType());
        wrapper.orderByAsc(CreativeWork::getSort).orderByDesc(CreativeWork::getCreateTime);

        Page<CreativeWork> page = new Page<>(queryDTO.getPageNum(), queryDTO.getPageSize());
        return baseMapper.selectPage(page, wrapper);
    }

    /**
     * 查询所有启用的创意工具
     */
    @Override
    public List<CreativeWork> listEnabled() {
        LambdaQueryWrapper<CreativeWork> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(CreativeWork::getStatus, 1)
                .orderByAsc(CreativeWork::getSort)
                .orderByDesc(CreativeWork::getCreateTime);
        return baseMapper.selectList(wrapper);
    }

    /**
     * 新增创意工具
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long saveWork(CreativeWorkDTO dto) {
        CreativeWork work = new CreativeWork();
        BeanUtils.copyProperties(dto, work);
        if (work.getStatus() == null) {
            work.setStatus(1);
        }
        if (work.getSort() == null) {
            work.setSort(0);
        }
        baseMapper.insert(work);
        log.info("[创意工具新增] title={}, id={}", work.getTitle(), work.getId());
        return work.getId();
    }

    /**
     * 更新创意工具
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateWork(CreativeWorkDTO dto) {
        CreativeWork work = new CreativeWork();
        BeanUtils.copyProperties(dto, work);
        baseMapper.updateById(work);
        log.info("[创意工具更新] id={}", work.getId());
    }
}
