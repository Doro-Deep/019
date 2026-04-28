package com.university.competition.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 作品附件实体类
 * 管理参赛作品的附件文件
 *
 * 文件管理：
 * - 支持多种文件格式：PDF, Word, PPT, 图片, 视频等
 * - 文件大小限制可在竞赛配置中设置
 * - 支持多文件上传
 *
 * @author competition-system
 * @version 1.0.0
 */
@Data
@TableName("work_attachment")
public class WorkAttachment implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 主键ID
     */
    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 作品ID
     */
    private Long workId;

    /**
     * 竞赛ID
     */
    private Long competitionId;

    /**
     * 文件名称（原始名称）
     */
    private String fileName;

    /**
     * 存储文件名（服务器上的文件名）
     */
    private String storageName;

    /**
     * 文件路径（相对路径）
     */
    private String filePath;

    /**
     * 文件大小（字节）
     */
    private Long fileSize;

    /**
     * 文件类型（MIME类型）
     */
    private String fileType;

    /**
     * 文件扩展名
     */
    private String fileExtension;

    /**
     * 附件类型
     * DOCUMENT-文档, IMAGE-图片, VIDEO-视频, OTHER-其他
     */
    private String attachmentType;

    /**
     * 描述
     */
    private String description;

    /**
     * 排序
     */
    private Integer sortOrder;

    /**
     * 是否已删除
     * 逻辑删除标识
     */
    @TableLogic
    private Integer deleted;

    /**
     * 创建时间
     */
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    /**
     * 更新时间
     */
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;

    /**
     * 上传人ID
     */
    private Long uploaderId;
}
