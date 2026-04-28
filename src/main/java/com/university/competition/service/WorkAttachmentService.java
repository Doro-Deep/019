package com.university.competition.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.university.competition.entity.WorkAttachment;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

/**
 * 作品附件服务接口
 *
 * @author competition-system
 * @version 1.0.0
 */
public interface WorkAttachmentService extends IService<WorkAttachment> {

    /**
     * 获取作品附件列表
     * @param workId 作品ID
     * @return 附件列表
     */
    List<WorkAttachment> getByWorkId(Long workId);

    /**
     * 上传文件
     * @param file 文件
     * @param workId 作品ID
     * @param competitionId 竞赛ID
     * @param description 描述
     * @return 附件信息
     */
    WorkAttachment uploadFile(MultipartFile file, Long workId, Long competitionId, String description);

    /**
     * 批量上传文件
     * @param files 文件列表
     * @param workId 作品ID
     * @param competitionId 竞赛ID
     * @return 附件列表
     */
    List<WorkAttachment> batchUploadFiles(List<MultipartFile> files, Long workId, Long competitionId);

    /**
     * 删除附件
     * @param attachmentId 附件ID
     * @return 是否成功
     */
    boolean deleteAttachment(Long attachmentId);

    /**
     * 校验文件格式
     * @param file 文件
     * @param allowedTypes 允许的文件类型列表
     * @param maxSize 最大文件大小（MB）
     * @return 校验结果，null表示通过
     */
    String validateFile(MultipartFile file, List<String> allowedTypes, long maxSize);

    /**
     * 获取文件存储路径
     * @return 存储路径
     */
    String getStoragePath();
}
