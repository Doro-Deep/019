package com.university.competition.service.impl;

import cn.hutool.core.io.FileUtil;
import cn.hutool.core.util.IdUtil;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.university.competition.common.BusinessException;
import com.university.competition.common.Constants;
import com.university.competition.entity.WorkAttachment;
import com.university.competition.mapper.WorkAttachmentMapper;
import com.university.competition.service.WorkAttachmentService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * 作品附件服务实现类
 *
 * 文件上传规则：
 * 1. 所有文件按日期分目录存储
 * 2. 文件名使用UUID重命名，避免冲突
 * 3. 支持的文件类型：PDF, DOC, DOCX, PPT, PPTX, XLS, XLSX, 图片, 视频等
 * 4. 文件大小限制可在竞赛配置中设置
 *
 * @author competition-system
 * @version 1.0.0
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class WorkAttachmentServiceImpl extends ServiceImpl<WorkAttachmentMapper, WorkAttachment> implements WorkAttachmentService {

    private final WorkAttachmentMapper workAttachmentMapper;

    @Value("${app.upload.path:D:/competition_uploads/}")
    private String uploadPath;

    /**
     * 允许的图片类型
     */
    private static final List<String> IMAGE_TYPES = Arrays.asList("jpg", "jpeg", "png", "gif", "bmp", "webp");

    /**
     * 允许的文档类型
     */
    private static final List<String> DOCUMENT_TYPES = Arrays.asList("pdf", "doc", "docx", "ppt", "pptx", "xls", "xlsx", "txt", "md");

    /**
     * 允许的视频类型
     */
    private static final List<String> VIDEO_TYPES = Arrays.asList("mp4", "avi", "mov", "wmv", "flv", "mkv");

    /**
     * 允许的压缩包类型
     */
    private static final List<String> ARCHIVE_TYPES = Arrays.asList("zip", "rar", "7z", "tar", "gz");

    @Override
    public List<WorkAttachment> getByWorkId(Long workId) {
        return workAttachmentMapper.selectByWorkId(workId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public WorkAttachment uploadFile(MultipartFile file, Long workId, Long competitionId, String description) {
        // 检查文件是否为空
        if (file == null || file.isEmpty()) {
            throw new BusinessException("文件不能为空");
        }

        // 获取文件信息
        String originalFilename = file.getOriginalFilename();
        String fileExtension = FileUtil.extName(originalFilename).toLowerCase();
        long fileSize = file.getSize();

        // 验证文件大小（默认最大100MB）
        long maxSize = 100 * 1024 * 1024; // 100MB
        if (fileSize > maxSize) {
            throw new BusinessException("文件大小不能超过100MB");
        }

        // 生成存储文件名（UUID + 原扩展名）
        String storageName = IdUtil.simpleUUID() + "." + fileExtension;

        // 按日期分目录存储
        String dateDir = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyy/MM/dd"));
        String relativePath = dateDir + "/" + storageName;
        String fullPath = uploadPath + relativePath;

        // 创建目录
        File destFile = new File(fullPath);
        if (!destFile.getParentFile().exists()) {
            destFile.getParentFile().mkdirs();
        }

        // 保存文件
        try {
            file.transferTo(destFile);
        } catch (IOException e) {
            log.error("文件上传失败", e);
            throw new BusinessException("文件上传失败：" + e.getMessage());
        }

        // 确定附件类型
        String attachmentType = determineAttachmentType(fileExtension);

        // 保存附件记录
        WorkAttachment attachment = new WorkAttachment();
        attachment.setWorkId(workId);
        attachment.setCompetitionId(competitionId);
        attachment.setFileName(originalFilename);
        attachment.setStorageName(storageName);
        attachment.setFilePath(relativePath);
        attachment.setFileSize(fileSize);
        attachment.setFileType(file.getContentType());
        attachment.setFileExtension(fileExtension);
        attachment.setAttachmentType(attachmentType);
        attachment.setDescription(description);

        save(attachment);

        log.info("文件上传成功: workId={}, fileName={}, storageName={}", workId, originalFilename, storageName);
        return attachment;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public List<WorkAttachment> batchUploadFiles(List<MultipartFile> files, Long workId, Long competitionId) {
        List<WorkAttachment> attachments = new ArrayList<>();
        for (MultipartFile file : files) {
            if (file != null && !file.isEmpty()) {
                WorkAttachment attachment = uploadFile(file, workId, competitionId, null);
                attachments.add(attachment);
            }
        }
        return attachments;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean deleteAttachment(Long attachmentId) {
        WorkAttachment attachment = getById(attachmentId);
        if (attachment == null) {
            throw new BusinessException("附件不存在");
        }

        // 删除数据库记录
        boolean success = removeById(attachmentId);

        // 同时删除物理文件
        if (success) {
            String fullPath = uploadPath + attachment.getFilePath();
            File file = new File(fullPath);
            if (file.exists()) {
                file.delete();
            }
            log.info("删除附件成功: attachmentId={}, fileName={}", attachmentId, attachment.getFileName());
        }

        return success;
    }

    @Override
    public String validateFile(MultipartFile file, List<String> allowedTypes, long maxSize) {
        if (file == null || file.isEmpty()) {
            return "文件不能为空";
        }

        String originalFilename = file.getOriginalFilename();
        String fileExtension = FileUtil.extName(originalFilename).toLowerCase();
        long fileSize = file.getSize();

        // 验证文件大小
        if (fileSize > maxSize * 1024 * 1024) {
            return "文件大小不能超过" + maxSize + "MB，当前文件：" + originalFilename;
        }

        // 验证文件类型
        if (allowedTypes != null && !allowedTypes.isEmpty()) {
            boolean allowed = allowedTypes.stream()
                    .anyMatch(type -> type.equalsIgnoreCase(fileExtension));
            if (!allowed) {
                return "不支持的文件格式：" + fileExtension + "，支持的格式：" + String.join(", ", allowedTypes);
            }
        }

        return null; // 校验通过
    }

    @Override
    public String getStoragePath() {
        return uploadPath;
    }

    /**
     * 确定附件类型
     * @param extension 文件扩展名
     * @return 附件类型
     */
    private String determineAttachmentType(String extension) {
        if (IMAGE_TYPES.contains(extension)) {
            return "IMAGE";
        } else if (DOCUMENT_TYPES.contains(extension)) {
            return "DOCUMENT";
        } else if (VIDEO_TYPES.contains(extension)) {
            return "VIDEO";
        } else if (ARCHIVE_TYPES.contains(extension)) {
            return "ARCHIVE";
        } else {
            return "OTHER";
        }
    }
}
