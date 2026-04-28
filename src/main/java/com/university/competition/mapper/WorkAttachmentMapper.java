package com.university.competition.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.university.competition.entity.WorkAttachment;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * 作品附件数据访问层
 *
 * @author competition-system
 * @version 1.0.0
 */
@Mapper
public interface WorkAttachmentMapper extends BaseMapper<WorkAttachment> {

    /**
     * 根据作品ID查询附件列表
     * @param workId 作品ID
     * @return 附件列表
     */
    @Select("SELECT * FROM work_attachment WHERE work_id = #{workId} " +
            "AND deleted = 0 ORDER BY sort_order, create_time")
    List<WorkAttachment> selectByWorkId(@Param("workId") Long workId);

    /**
     * 查询特定类型的附件
     * @param workId 作品ID
     * @param attachmentType 附件类型
     * @return 附件列表
     */
    @Select("SELECT * FROM work_attachment WHERE work_id = #{workId} " +
            "AND attachment_type = #{attachmentType} AND deleted = 0 ORDER BY sort_order")
    List<WorkAttachment> selectByWorkIdAndType(@Param("workId") Long workId, @Param("attachmentType") String attachmentType);
}
