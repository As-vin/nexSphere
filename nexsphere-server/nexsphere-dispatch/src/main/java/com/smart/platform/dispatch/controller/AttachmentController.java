/**
 * @module 调度中心模块
 * @fileName AttachmentController
 * @desc 通用附件 REST API 控制器
 * @author Smart Platform Team
 * @createTime 2026-06-23
 */
package com.smart.platform.dispatch.controller;

import com.smart.platform.dispatch.domain.entity.Attachment;
import com.smart.platform.dispatch.service.AttachmentService;
import com.smart.platform.system.result.Result;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.OutputStream;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.List;

/**
 * 通用附件接口控制器
 * <p>
 * 所有接口统一返回 {@link Result} 包装对象，仅使用 GET/POST 两种请求方式。
 * 支持任意业务模块通过 bizId + bizType 上传、查询、下载、删除附件。
 * </p>
 */
@RestController
@RequestMapping("/api/v1/attachment")
@RequiredArgsConstructor
public class AttachmentController {

    private final AttachmentService attachmentService;

    /**
     * @api {GET} /api/v1/attachment/list/{bizType}/{bizId} 查询附件列表
     * @apiName listAttachments
     * @apiGroup 通用附件
     * @apiDesc 根据业务类型和业务ID查询附件列表（不含文件二进制数据）
     * @param bizType 业务类型（如 project/member/device）
     * @param bizId   业务ID
     * @return 附件列表
     */
    @GetMapping("/list/{bizType}/{bizId}")
    public Result<List<Attachment>> listAttachments(@PathVariable String bizType,
                                                     @PathVariable Long bizId) {
        return Result.success(attachmentService.listByBiz(bizId, bizType));
    }

    /**
     * @api {POST} /api/v1/attachment/upload 上传附件
     * @apiName uploadAttachment
     * @apiGroup 通用附件
     * @apiDesc 上传通用附件，支持任意文件类型，默认存储到数据库
     * @param bizId   业务ID
     * @param bizType 业务类型
     * @param file    文件
     * @return 附件ID
     */
    @PostMapping("/upload")
    public Result<Long> uploadAttachment(@RequestParam Long bizId,
                                          @RequestParam String bizType,
                                          @RequestParam("file") MultipartFile file) {
        try {
            Attachment attachment = new Attachment();
            attachment.setBizId(bizId);
            attachment.setBizType(bizType);
            attachment.setFileName(file.getOriginalFilename());
            attachment.setFileType(file.getContentType());
            attachment.setFileSize(file.getSize());
            attachment.setFileData(file.getBytes());
            attachment.setStorageType("db");
            Long attachmentId = attachmentService.saveAttachment(attachment);
            return Result.success(attachmentId);
        } catch (Exception e) {
            throw new RuntimeException("上传附件失败", e);
        }
    }

    /**
     * @api {GET} /api/v1/attachment/download/{id} 下载附件
     * @apiName downloadAttachment
     * @apiGroup 通用附件
     * @apiDesc 根据附件ID下载文件
     * @param id       附件ID
     * @param response HTTP响应
     */
    @GetMapping("/download/{id}")
    public void downloadAttachment(@PathVariable Long id, HttpServletResponse response) {
        Attachment attachment = attachmentService.getById(id);
        response.setContentType(attachment.getFileType() != null ? attachment.getFileType() : "application/octet-stream");
        String filename = URLEncoder.encode(attachment.getFileName(), StandardCharsets.UTF_8).replaceAll("\\+", "%20");
        response.setHeader("Content-Disposition", "attachment; filename=" + filename);
        try (OutputStream os = response.getOutputStream()) {
            os.write(attachment.getFileData());
            os.flush();
        } catch (Exception e) {
            throw new RuntimeException("下载附件失败", e);
        }
    }

    /**
     * @api {POST} /api/v1/attachment/delete/{id} 删除附件
     * @apiName deleteAttachment
     * @apiGroup 通用附件
     * @apiDesc 逻辑删除附件
     * @param id 附件ID
     * @return 成功提示
     */
    @PostMapping("/delete/{id}")
    public Result<Void> deleteAttachment(@PathVariable Long id) {
        attachmentService.deleteAttachment(id);
        return Result.success();
    }
}
