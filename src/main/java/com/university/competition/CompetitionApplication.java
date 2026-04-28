package com.university.competition;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * 高校竞赛作品提交与评审打分系统
 * 系统主启动类
 *
 * 功能模块：
 * 1. 用户权限系统（管理员、评委、参赛者）
 * 2. 竞赛项目创建与管理
 * 3. 作品在线提交与格式校验
 * 4. 评委分配与盲审
 * 5. 分项打分与分数加权统计
 * 6. 获奖等级自动评定
 * 7. 作品资料归档查询
 *
 * @author competition-system
 * @version 1.0.0
 */
@SpringBootApplication
@MapperScan("com.university.competition.mapper")
public class CompetitionApplication {

    public static void main(String[] args) {
        SpringApplication.run(CompetitionApplication.class, args);
        System.out.println("========================================");
        System.out.println("  高校竞赛作品提交与评审打分系统启动成功  ");
        System.out.println("  访问地址: http://localhost:8080/competition");
        System.out.println("  接口文档: http://localhost:8080/competition/doc.html");
        System.out.println("========================================");
    }
}
