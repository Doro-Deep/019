package com.university.competition.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.university.competition.entity.User;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * 用户数据访问层
 *
 * @author competition-system
 * @version 1.0.0
 */
@Mapper
public interface UserMapper extends BaseMapper<User> {

    /**
     * 根据用户名查询用户
     * @param username 用户名
     * @return 用户对象
     */
    @Select("SELECT * FROM sys_user WHERE username = #{username} AND deleted = 0")
    User selectByUsername(@Param("username") String username);

    /**
     * 根据角色查询用户列表
     * @param role 角色
     * @return 用户列表
     */
    @Select("SELECT * FROM sys_user WHERE role = #{role} AND deleted = 0 AND status = 1 ORDER BY create_time DESC")
    List<User> selectByRole(@Param("role") String role);

    /**
     * 查询评委列表
     * @return 评委列表
     */
    @Select("SELECT id, username, real_name, department, phone, email FROM sys_user " +
            "WHERE role = 'JUDGE' AND deleted = 0 AND status = 1 ORDER BY create_time DESC")
    List<User> selectJudgeList();

    /**
     * 验证用户名是否存在
     * @param username 用户名
     * @param excludeId 排除的用户ID（用于更新时）
     * @return 是否存在
     */
    @Select("<script>" +
            "SELECT COUNT(*) FROM sys_user WHERE username = #{username} AND deleted = 0 " +
            "<if test='excludeId != null'>AND id != #{excludeId}</if>" +
            "</script>")
    int countByUsername(@Param("username") String username, @Param("excludeId") Long excludeId);
}
