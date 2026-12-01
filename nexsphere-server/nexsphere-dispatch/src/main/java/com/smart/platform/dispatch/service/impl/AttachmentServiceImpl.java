/**
 * @module 调度中心模块
 * @fileName AttachmentServiceImpl
 * @desc 通用附件业务逻辑实现
 * @author Smart Platform Team
 * @createTime 2026-06-23
 */
package com.smart.platform.dispatch.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.smart.platform.dispatch.domain.entity.Attachment;
import com.smart.platform.dispatch.mapper.AttachmentMapper;
import com.smart.platform.dispatch.service.AttachmentService;
import com.smart.platform.system.exception.BusinessException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 通用附件 Service 实现
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AttachmentServiceImpl extends ServiceImpl<AttachmentMapper, Attachment> implements AttachmentService {

    private static final int ERR_ATTACHMENT_NOT_FOUND = 4011;

    @Override
    public List<Attachment> listByBiz(Long bizId, String bizType) {
        return baseMapper.selectByBiz(bizId, bizType);
    }

    @Override
    public Attachment getById(Long id) {
        Attachment attachment = super.getById(id);
        if (attachment == null) {
            throw new BusinessException(ERR_ATTACHMENT_NOT_FOUND, "附件不存在");
        }
        return attachment;
    }

    @Override
    public Long saveAttachment(Attachment attachment) {
        save(attachment);
        return attachment.getId();
    }

    @Override
    public void deleteAttachment(Long id) {
        baseMapper.deletePhysicalById(id);
    }
}
