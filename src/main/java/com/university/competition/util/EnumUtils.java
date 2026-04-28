package com.university.competition.util;

import com.university.competition.enums.*;
import com.university.competition.vo.EnumOptionVO;
import lombok.extern.slf4j.Slf4j;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 枚举工具类
 * 提供枚举类型的通用操作，动态获取枚举选项
 *
 * 设计说明：
 * - 统一管理所有枚举类型的获取
 * - 支持将枚举转换为前端使用的EnumOptionVO
 * - 支持根据代码获取枚举描述
 * - 支持缓存常用的枚举列表（可优化）
 *
 * @author competition-system
 * @version 1.0.0
 */
@Slf4j
public class EnumUtils {

    /**
     * 获取用户角色枚举选项列表
     * @return 角色选项列表
     */
    public static List<EnumOptionVO<String>> getRoleOptions() {
        return Arrays.stream(UserRoleEnum.values())
                .map(role -> EnumOptionVO.<String>builder()
                        .code(role.getCode())
                        .name(role.getName())
                        .sort(getRoleSortOrder(role.getCode()))
                        .description(getRoleDescription(role.getCode()))
                        .build())
                .sorted((a, b) -> a.getSort().compareTo(b.getSort()))
                .collect(Collectors.toList());
    }

    /**
     * 获取竞赛状态枚举选项列表
     * @return 竞赛状态选项列表
     */
    public static List<EnumOptionVO<String>> getCompetitionStatusOptions() {
        return Arrays.stream(CompetitionStatusEnum.values())
                .map(status -> EnumOptionVO.<String>builder()
                        .code(status.getCode())
                        .name(status.getName())
                        .build())
                .collect(Collectors.toList());
    }

    /**
     * 获取作品状态枚举选项列表
     * @return 作品状态选项列表
     */
    public static List<EnumOptionVO<String>> getWorkStatusOptions() {
        return Arrays.stream(WorkStatusEnum.values())
                .map(status -> EnumOptionVO.<String>builder()
                        .code(status.getCode())
                        .name(status.getName())
                        .build())
                .collect(Collectors.toList());
    }

    /**
     * 获取评委分配状态枚举选项列表
     * @return 分配状态选项列表
     */
    public static List<EnumOptionVO<String>> getAssignmentStatusOptions() {
        return Arrays.stream(AssignmentStatusEnum.values())
                .map(status -> EnumOptionVO.<String>builder()
                        .code(status.getCode())
                        .name(status.getName())
                        .build())
                .collect(Collectors.toList());
    }

    /**
     * 获取获奖等级枚举选项列表
     * @return 获奖等级选项列表
     */
    public static List<EnumOptionVO<String>> getAwardLevelOptions() {
        return Arrays.stream(AwardLevelEnum.values())
                .map(level -> EnumOptionVO.<String>builder()
                        .code(level.getCode())
                        .name(level.getName())
                        .sort(getAwardLevelSortOrder(level.getCode()))
                        .build())
                .sorted((a, b) -> a.getSort().compareTo(b.getSort()))
                .collect(Collectors.toList());
    }

    /**
     * 获取竞赛类型枚举选项列表（从常量或配置）
     * @return 竞赛类型选项列表
     */
    public static List<EnumOptionVO<String>> getCompetitionTypeOptions() {
        List<EnumOptionVO<String>> options = new ArrayList<>();
        options.add(new EnumOptionVO<>("TECHNOLOGY", "科技类", "包含程序设计、人工智能、大数据等技术竞赛"));
        options.add(new EnumOptionVO<>("DESIGN", "设计类", "包含UI设计、产品设计、视觉传达等设计竞赛"));
        options.add(new EnumOptionVO<>("BUSINESS", "创业类", "包含商业计划、创业项目、创新方案等竞赛"));
        options.add(new EnumOptionVO<>("ART", "艺术类", "包含音乐、舞蹈、绘画、摄影等艺术竞赛"));
        return options;
    }

    /**
     * 获取竞赛级别枚举选项列表
     * @return 竞赛级别选项列表
     */
    public static List<EnumOptionVO<String>> getCompetitionLevelOptions() {
        List<EnumOptionVO<String>> options = new ArrayList<>();
        options.add(new EnumOptionVO<>("SCHOOL", "校级", "学校内部举办的竞赛"));
        options.add(new EnumOptionVO<>("PROVINCIAL", "省级", "省级行政区域举办的竞赛"));
        options.add(new EnumOptionVO<>("NATIONAL", "国家级", "全国性的竞赛"));
        options.add(new EnumOptionVO<>("INTERNATIONAL", "国际级", "国际性的竞赛"));
        return options;
    }

    /**
     * 获取附件类型枚举选项列表
     * @return 附件类型选项列表
     */
    public static List<EnumOptionVO<String>> getAttachmentTypeOptions() {
        List<EnumOptionVO<String>> options = new ArrayList<>();
        options.add(new EnumOptionVO<>("DOCUMENT", "文档", "PDF、Word、PPT、Excel等文档文件"));
        options.add(new EnumOptionVO<>("IMAGE", "图片", "JPG、PNG、GIF等图片文件"));
        options.add(new EnumOptionVO<>("VIDEO", "视频", "MP4、AVI、MOV等视频文件"));
        options.add(new EnumOptionVO<>("ARCHIVE", "压缩包", "ZIP、RAR、7Z等压缩文件"));
        options.add(new EnumOptionVO<>("OTHER", "其他", "其他类型的文件"));
        return options;
    }

    // ==================== 以下是获取枚举描述的方法 ====================

    /**
     * 根据代码获取用户角色名称
     * @param code 角色代码
     * @return 角色名称
     */
    public static String getRoleName(String code) {
        UserRoleEnum role = UserRoleEnum.getByCode(code);
        return role != null ? role.getName() : code;
    }

    /**
     * 根据代码获取竞赛状态名称
     * @param code 状态代码
     * @return 状态名称
     */
    public static String getCompetitionStatusName(String code) {
        CompetitionStatusEnum status = CompetitionStatusEnum.getByCode(code);
        return status != null ? status.getName() : code;
    }

    /**
     * 根据代码获取作品状态名称
     * @param code 状态代码
     * @return 状态名称
     */
    public static String getWorkStatusName(String code) {
        WorkStatusEnum status = WorkStatusEnum.getByCode(code);
        return status != null ? status.getName() : code;
    }

    /**
     * 根据代码获取获奖等级名称
     * @param code 等级代码
     * @return 等级名称
     */
    public static String getAwardLevelName(String code) {
        AwardLevelEnum level = AwardLevelEnum.getByCode(code);
        if (level != null) {
            return level.getName();
        }
        // 尝试按名称匹配
        AwardLevelEnum byName = AwardLevelEnum.getByName(code);
        return byName != null ? byName.getName() : code;
    }

    /**
     * 获取竞赛类型名称
     * @param code 类型代码
     * @return 类型名称
     */
    public static String getCompetitionTypeName(String code) {
        Map<String, String> typeMap = Map.of(
                "TECHNOLOGY", "科技类",
                "DESIGN", "设计类",
                "BUSINESS", "创业类",
                "ART", "艺术类"
        );
        return typeMap.getOrDefault(code, code);
    }

    /**
     * 获取竞赛级别名称
     * @param code 级别代码
     * @return 级别名称
     */
    public static String getCompetitionLevelName(String code) {
        Map<String, String> levelMap = Map.of(
                "SCHOOL", "校级",
                "PROVINCIAL", "省级",
                "NATIONAL", "国家级",
                "INTERNATIONAL", "国际级"
        );
        return levelMap.getOrDefault(code, code);
    }

    // ==================== 私有辅助方法 ====================

    /**
     * 获取角色排序顺序
     * @param code 角色代码
     * @return 排序值
     */
    private static Integer getRoleSortOrder(String code) {
        switch (code) {
            case "ADMIN": return 1;
            case "JUDGE": return 2;
            case "STUDENT": return 3;
            default: return 99;
        }
    }

    /**
     * 获取角色描述
     * @param code 角色代码
     * @return 描述
     */
    private static String getRoleDescription(String code) {
        switch (code) {
            case "ADMIN":
                return "系统管理员，拥有系统的所有权限，可以管理用户、竞赛、作品、奖项等所有资源";
            case "JUDGE":
                return "评委，负责评审分配给自己的作品，可以进行分项打分和填写评语";
            case "STUDENT":
                return "参赛者，可以报名参加竞赛、提交作品、查看评审结果和获奖情况";
            default:
                return "";
        }
    }

    /**
     * 获取获奖等级排序顺序
     * @param code 等级代码
     * @return 排序值
     */
    private static Integer getAwardLevelSortOrder(String code) {
        switch (code) {
            case "SPECIAL": return 1;    // 特等奖
            case "FIRST": return 2;      // 一等奖
            case "SECOND": return 3;     // 二等奖
            case "THIRD": return 4;      // 三等奖
            case "EXCELLENCE": return 5; // 优秀奖
            default: return 99;
        }
    }
}
