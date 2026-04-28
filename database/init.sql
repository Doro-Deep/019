-- ============================================================
-- 高校竞赛作品提交与评审打分系统 - 数据库设计
-- 数据库: competition_system
-- 字符集: utf8mb4
-- 排序规则: utf8mb4_unicode_ci
-- ============================================================

-- 创建数据库
CREATE DATABASE IF NOT EXISTS competition_system DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

USE competition_system;

-- ============================================================
-- 1. 用户表 (sys_user)
-- 存储系统所有用户信息，包括管理员、评委、参赛者
-- ============================================================
DROP TABLE IF EXISTS `sys_user`;
CREATE TABLE `sys_user` (
    `id` BIGINT(20) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `username` VARCHAR(50) NOT NULL COMMENT '用户名/账号',
    `password` VARCHAR(255) NOT NULL COMMENT '密码（加密存储）',
    `real_name` VARCHAR(50) DEFAULT NULL COMMENT '真实姓名',
    `role` VARCHAR(20) NOT NULL DEFAULT 'STUDENT' COMMENT '角色：ADMIN-管理员, JUDGE-评委, STUDENT-参赛者',
    `student_id` VARCHAR(30) DEFAULT NULL COMMENT '学号/工号',
    `department` VARCHAR(100) DEFAULT NULL COMMENT '所属学院/部门',
    `major` VARCHAR(100) DEFAULT NULL COMMENT '专业（仅学生）',
    `grade` VARCHAR(20) DEFAULT NULL COMMENT '年级（仅学生）',
    `phone` VARCHAR(20) DEFAULT NULL COMMENT '手机号码',
    `email` VARCHAR(100) DEFAULT NULL COMMENT '邮箱',
    `avatar` VARCHAR(500) DEFAULT NULL COMMENT '头像URL',
    `gender` VARCHAR(10) DEFAULT NULL COMMENT '性别：MALE-男, FEMALE-女',
    `status` TINYINT(1) DEFAULT 1 COMMENT '状态：1-启用, 0-禁用',
    `last_login_time` DATETIME DEFAULT NULL COMMENT '最后登录时间',
    `last_login_ip` VARCHAR(50) DEFAULT NULL COMMENT '最后登录IP',
    `deleted` TINYINT(1) DEFAULT 0 COMMENT '逻辑删除标识：0-未删除, 1-已删除',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `create_by` BIGINT(20) DEFAULT NULL COMMENT '创建人ID',
    `update_by` BIGINT(20) DEFAULT NULL COMMENT '更新人ID',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_username` (`username`),
    KEY `idx_role` (`role`),
    KEY `idx_student_id` (`student_id`),
    KEY `idx_deleted` (`deleted`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户表';

-- ============================================================
-- 2. 竞赛项目表 (competition)
-- 存储竞赛项目信息
-- ============================================================
DROP TABLE IF EXISTS `competition`;
CREATE TABLE `competition` (
    `id` BIGINT(20) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `name` VARCHAR(200) NOT NULL COMMENT '竞赛名称',
    `code` VARCHAR(50) NOT NULL COMMENT '竞赛编号',
    `description` VARCHAR(1000) DEFAULT NULL COMMENT '竞赛简介',
    `detail` TEXT COMMENT '竞赛详情/规则说明',
    `type` VARCHAR(50) DEFAULT NULL COMMENT '竞赛类型：TECHNOLOGY-科技类, DESIGN-设计类, BUSINESS-创业类, ART-艺术类',
    `level` VARCHAR(50) DEFAULT NULL COMMENT '竞赛级别：SCHOOL-校级, PROVINCIAL-省级, NATIONAL-国家级, INTERNATIONAL-国际级',
    `cover_image` VARCHAR(500) DEFAULT NULL COMMENT '封面图片URL',
    `registration_start_time` DATETIME DEFAULT NULL COMMENT '报名开始时间',
    `registration_end_time` DATETIME DEFAULT NULL COMMENT '报名截止时间',
    `submission_start_time` DATETIME DEFAULT NULL COMMENT '作品提交开始时间',
    `submission_end_time` DATETIME DEFAULT NULL COMMENT '作品提交截止时间',
    `review_start_time` DATETIME DEFAULT NULL COMMENT '评审开始时间',
    `review_end_time` DATETIME DEFAULT NULL COMMENT '评审截止时间',
    `publish_time` DATETIME DEFAULT NULL COMMENT '结果公布时间',
    `status` VARCHAR(30) NOT NULL DEFAULT 'DRAFT' COMMENT '状态：DRAFT-草稿, PUBLISHED-已发布, REGISTRATION_CLOSED-报名截止, REVIEWING-评审中, COMPLETED-已完成, CANCELLED-已取消',
    `work_requirements` TEXT COMMENT '作品要求（JSON格式）',
    `scoring_criteria` TEXT COMMENT '评分标准（JSON格式）',
    `award_settings` TEXT COMMENT '奖项设置（JSON格式）',
    `max_participants` INT(11) DEFAULT -1 COMMENT '最大参赛人数（-1表示不限制）',
    `participant_count` INT(11) DEFAULT 0 COMMENT '已报名人数',
    `archived` TINYINT(1) DEFAULT 0 COMMENT '是否已归档：1-是, 0-否',
    `deleted` TINYINT(1) DEFAULT 0 COMMENT '逻辑删除标识',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `create_by` BIGINT(20) DEFAULT NULL COMMENT '创建人ID',
    `update_by` BIGINT(20) DEFAULT NULL COMMENT '更新人ID',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_code` (`code`),
    KEY `idx_status` (`status`),
    KEY `idx_create_time` (`create_time`),
    KEY `idx_deleted` (`deleted`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='竞赛项目表';

-- ============================================================
-- 3. 作品表 (work)
-- 存储参赛作品信息
-- ============================================================
DROP TABLE IF EXISTS `work`;
CREATE TABLE `work` (
    `id` BIGINT(20) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `work_code` VARCHAR(50) NOT NULL COMMENT '作品编号（盲审用）',
    `title` VARCHAR(200) NOT NULL COMMENT '作品名称',
    `description` VARCHAR(2000) DEFAULT NULL COMMENT '作品简介',
    `keywords` VARCHAR(500) DEFAULT NULL COMMENT '关键词（逗号分隔）',
    `competition_id` BIGINT(20) NOT NULL COMMENT '竞赛ID',
    `submitter_id` BIGINT(20) NOT NULL COMMENT '提交人ID',
    `team_members` TEXT COMMENT '团队成员（JSON格式）',
    `advisor` VARCHAR(100) DEFAULT NULL COMMENT '指导教师',
    `status` VARCHAR(30) NOT NULL DEFAULT 'DRAFT' COMMENT '状态：DRAFT-草稿, SUBMITTED-已提交, CHECKING-格式校验中, CHECK_PASS-校验通过, CHECK_FAIL-校验不通过, REVIEWING-评审中, REVIEWED-已评审, AWARDED-已获奖',
    `final_score` DECIMAL(10,2) DEFAULT NULL COMMENT '最终得分',
    `rank` INT(11) DEFAULT NULL COMMENT '排名',
    `award_level` VARCHAR(50) DEFAULT NULL COMMENT '获奖等级',
    `archived` TINYINT(1) DEFAULT 0 COMMENT '是否已归档：1-是, 0-否',
    `check_remark` VARCHAR(500) DEFAULT NULL COMMENT '格式校验备注',
    `submit_time` DATETIME DEFAULT NULL COMMENT '提交时间',
    `last_modify_time` DATETIME DEFAULT NULL COMMENT '最后修改时间',
    `deleted` TINYINT(1) DEFAULT 0 COMMENT '逻辑删除标识',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_work_code` (`work_code`),
    KEY `idx_competition_id` (`competition_id`),
    KEY `idx_submitter_id` (`submitter_id`),
    KEY `idx_status` (`status`),
    KEY `idx_final_score` (`final_score`),
    KEY `idx_deleted` (`deleted`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='作品表';

-- ============================================================
-- 4. 评委分配表 (judge_assignment)
-- 存储评委与作品的分配关系，实现盲审机制
-- ============================================================
DROP TABLE IF EXISTS `judge_assignment`;
CREATE TABLE `judge_assignment` (
    `id` BIGINT(20) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `competition_id` BIGINT(20) NOT NULL COMMENT '竞赛ID',
    `work_id` BIGINT(20) NOT NULL COMMENT '作品ID',
    `work_code` VARCHAR(50) NOT NULL COMMENT '作品编号（盲审用）',
    `judge_id` BIGINT(20) NOT NULL COMMENT '评委ID',
    `sort_order` INT(11) DEFAULT 1 COMMENT '分配顺序',
    `status` VARCHAR(30) NOT NULL DEFAULT 'PENDING' COMMENT '状态：PENDING-待评审, REVIEWING-评审中, COMPLETED-已完成, ABANDONED-已放弃',
    `score` DECIMAL(10,2) DEFAULT NULL COMMENT '得分（加权总和）',
    `score_details` TEXT COMMENT '评分详情（JSON格式）',
    `comment` VARCHAR(2000) DEFAULT NULL COMMENT '评委评语',
    `score_time` DATETIME DEFAULT NULL COMMENT '评分时间',
    `score_ip` VARCHAR(50) DEFAULT NULL COMMENT '评分IP',
    `blind_review` TINYINT(1) DEFAULT 1 COMMENT '是否为盲审：1-是, 0-否',
    `deleted` TINYINT(1) DEFAULT 0 COMMENT '逻辑删除标识',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    KEY `idx_competition_id` (`competition_id`),
    KEY `idx_work_id` (`work_id`),
    KEY `idx_judge_id` (`judge_id`),
    KEY `idx_status` (`status`),
    KEY `idx_deleted` (`deleted`),
    UNIQUE KEY `uk_judge_work` (`judge_id`, `work_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='评委分配表';

-- ============================================================
-- 5. 评分记录表 (score_record)
-- 存储详细的分项打分记录
-- ============================================================
DROP TABLE IF EXISTS `score_record`;
CREATE TABLE `score_record` (
    `id` BIGINT(20) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `assignment_id` BIGINT(20) NOT NULL COMMENT '评委分配ID',
    `work_id` BIGINT(20) NOT NULL COMMENT '作品ID',
    `judge_id` BIGINT(20) NOT NULL COMMENT '评委ID',
    `competition_id` BIGINT(20) NOT NULL COMMENT '竞赛ID',
    `item_name` VARCHAR(100) NOT NULL COMMENT '评分项名称',
    `item_code` VARCHAR(50) DEFAULT NULL COMMENT '评分项代码',
    `weight` DECIMAL(5,4) DEFAULT NULL COMMENT '评分项权重',
    `max_score` DECIMAL(10,2) DEFAULT NULL COMMENT '该项满分',
    `score` DECIMAL(10,2) NOT NULL COMMENT '评委打分',
    `weighted_score` DECIMAL(10,2) DEFAULT NULL COMMENT '加权得分',
    `description` VARCHAR(500) DEFAULT NULL COMMENT '评分项说明',
    `sort_order` INT(11) DEFAULT 1 COMMENT '评分顺序',
    `deleted` TINYINT(1) DEFAULT 0 COMMENT '逻辑删除标识',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    KEY `idx_assignment_id` (`assignment_id`),
    KEY `idx_work_id` (`work_id`),
    KEY `idx_judge_id` (`judge_id`),
    KEY `idx_deleted` (`deleted`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='评分记录表';

-- ============================================================
-- 6. 作品附件表 (work_attachment)
-- 存储作品的附件文件
-- ============================================================
DROP TABLE IF EXISTS `work_attachment`;
CREATE TABLE `work_attachment` (
    `id` BIGINT(20) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `work_id` BIGINT(20) NOT NULL COMMENT '作品ID',
    `competition_id` BIGINT(20) NOT NULL COMMENT '竞赛ID',
    `file_name` VARCHAR(255) NOT NULL COMMENT '文件名称（原始名称）',
    `storage_name` VARCHAR(255) NOT NULL COMMENT '存储文件名',
    `file_path` VARCHAR(500) NOT NULL COMMENT '文件路径（相对路径）',
    `file_size` BIGINT(20) DEFAULT NULL COMMENT '文件大小（字节）',
    `file_type` VARCHAR(100) DEFAULT NULL COMMENT '文件类型（MIME类型）',
    `file_extension` VARCHAR(20) DEFAULT NULL COMMENT '文件扩展名',
    `attachment_type` VARCHAR(20) DEFAULT NULL COMMENT '附件类型：DOCUMENT-文档, IMAGE-图片, VIDEO-视频, OTHER-其他',
    `description` VARCHAR(500) DEFAULT NULL COMMENT '描述',
    `sort_order` INT(11) DEFAULT 1 COMMENT '排序',
    `deleted` TINYINT(1) DEFAULT 0 COMMENT '逻辑删除标识',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `uploader_id` BIGINT(20) DEFAULT NULL COMMENT '上传人ID',
    PRIMARY KEY (`id`),
    KEY `idx_work_id` (`work_id`),
    KEY `idx_competition_id` (`competition_id`),
    KEY `idx_deleted` (`deleted`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='作品附件表';

-- ============================================================
-- 7. 奖项记录表 (award_record)
-- 存储最终获奖结果
-- ============================================================
DROP TABLE IF EXISTS `award_record`;
CREATE TABLE `award_record` (
    `id` BIGINT(20) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `competition_id` BIGINT(20) NOT NULL COMMENT '竞赛ID',
    `work_id` BIGINT(20) NOT NULL COMMENT '作品ID',
    `work_title` VARCHAR(200) DEFAULT NULL COMMENT '作品名称',
    `work_code` VARCHAR(50) DEFAULT NULL COMMENT '作品编号',
    `team_name` VARCHAR(200) DEFAULT NULL COMMENT '参赛团队名称',
    `award_level` VARCHAR(50) NOT NULL COMMENT '获奖等级',
    `award_code` VARCHAR(50) DEFAULT NULL COMMENT '获奖等级代码',
    `rank` INT(11) DEFAULT NULL COMMENT '排名',
    `final_score` DECIMAL(10,2) DEFAULT NULL COMMENT '最终得分',
    `judge_count` INT(11) DEFAULT NULL COMMENT '评分人数',
    `certificate_no` VARCHAR(50) DEFAULT NULL COMMENT '证书编号',
    `certificate_url` VARCHAR(500) DEFAULT NULL COMMENT '证书URL',
    `status` VARCHAR(30) DEFAULT 'PENDING' COMMENT '状态：PENDING-待确认, CONFIRMED-已确认, PUBLISHED-已公布',
    `published` TINYINT(1) DEFAULT 0 COMMENT '是否公布：1-是, 0-否',
    `publish_time` DATETIME DEFAULT NULL COMMENT '公布时间',
    `remark` VARCHAR(500) DEFAULT NULL COMMENT '备注',
    `deleted` TINYINT(1) DEFAULT 0 COMMENT '逻辑删除标识',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `create_by` BIGINT(20) DEFAULT NULL COMMENT '创建人ID',
    PRIMARY KEY (`id`),
    KEY `idx_competition_id` (`competition_id`),
    KEY `idx_work_id` (`work_id`),
    KEY `idx_award_code` (`award_code`),
    KEY `idx_deleted` (`deleted`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='奖项记录表';

-- ============================================================
-- 8. 操作日志表 (operation_log)
-- 记录系统中的关键操作日志
-- ============================================================
DROP TABLE IF EXISTS `operation_log`;
CREATE TABLE `operation_log` (
    `id` BIGINT(20) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `module` VARCHAR(50) DEFAULT NULL COMMENT '操作模块',
    `operation_type` VARCHAR(50) DEFAULT NULL COMMENT '操作类型',
    `description` VARCHAR(500) DEFAULT NULL COMMENT '操作描述',
    `method` VARCHAR(200) DEFAULT NULL COMMENT '请求方法',
    `request_method` VARCHAR(10) DEFAULT NULL COMMENT '请求方式',
    `user_id` BIGINT(20) DEFAULT NULL COMMENT '操作人ID',
    `user_name` VARCHAR(50) DEFAULT NULL COMMENT '操作人姓名',
    `user_role` VARCHAR(20) DEFAULT NULL COMMENT '操作人角色',
    `request_url` VARCHAR(500) DEFAULT NULL COMMENT '请求URL',
    `request_ip` VARCHAR(50) DEFAULT NULL COMMENT '请求IP',
    `location` VARCHAR(100) DEFAULT NULL COMMENT '请求地点',
    `request_param` TEXT COMMENT '请求参数',
    `response_result` TEXT COMMENT '返回结果',
    `status` TINYINT(1) DEFAULT 1 COMMENT '操作状态：1-成功, 0-失败',
    `error_msg` TEXT COMMENT '错误消息',
    `cost_time` BIGINT(20) DEFAULT NULL COMMENT '消耗时间（毫秒）',
    `operation_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '操作时间',
    PRIMARY KEY (`id`),
    KEY `idx_user_id` (`user_id`),
    KEY `idx_module` (`module`),
    KEY `idx_operation_type` (`operation_type`),
    KEY `idx_operation_time` (`operation_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='操作日志表';

-- ============================================================
-- 初始化数据
-- ============================================================

-- 默认管理员账号（密码：123456，已加密）
-- 密码加密使用 BCrypt，以下是 123456 的加密结果
INSERT INTO `sys_user` (`username`, `password`, `real_name`, `role`, `department`, `phone`, `email`, `status`) VALUES
('admin', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iAt6Z5E', '系统管理员', 'ADMIN', '信息技术中心', '13800138000', 'admin@university.edu.cn', 1);

-- 示例评委账号
INSERT INTO `sys_user` (`username`, `password`, `real_name`, `role`, `department`, `phone`, `email`, `status`) VALUES
('judge1', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iAt6Z5E', '张教授', 'JUDGE', '计算机学院', '13800138001', 'judge1@university.edu.cn', 1),
('judge2', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iAt6Z5E', '李教授', 'JUDGE', '信息工程学院', '13800138002', 'judge2@university.edu.cn', 1),
('judge3', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iAt6Z5E', '王教授', 'JUDGE', '软件学院', '13800138003', 'judge3@university.edu.cn', 1);

-- 示例学生账号
INSERT INTO `sys_user` (`username`, `password`, `real_name`, `role`, `student_id`, `department`, `major`, `grade`, `phone`, `email`, `status`) VALUES
('student1', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iAt6Z5E', '张三', 'STUDENT', '2021001', '计算机学院', '计算机科学与技术', '2021级', '13900139001', 'student1@university.edu.cn', 1),
('student2', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iAt6Z5E', '李四', 'STUDENT', '2021002', '计算机学院', '软件工程', '2021级', '13900139002', 'student2@university.edu.cn', 1);

-- 示例竞赛
INSERT INTO `competition` (`name`, `code`, `description`, `detail`, `type`, `level`, `status`, `work_requirements`, `scoring_criteria`, `award_settings`) VALUES
('第十届大学生程序设计竞赛', 'COMP20240001', '面向全体学生的程序设计竞赛，旨在培养学生的编程能力和创新思维。', '一、竞赛主题\n主题不限，鼓励创新\n\n二、参赛要求\n1. 在校本科生、研究生均可参加\n2. 可个人或组队参赛，每队不超过3人\n3. 作品需为原创\n\n三、作品要求\n1. 提交完整的源代码和说明文档\n2. 支持Web应用、桌面应用、移动应用等多种形式\n3. 代码需规范，有适当注释', 'TECHNOLOGY', 'SCHOOL', 'PUBLISHED',
'{"fileTypes":["pdf","doc","docx","zip","rar"], "maxSize":100, "maxFiles":10}',
'[{"name":"创新性","code":"INNOVATION","weight":0.30,"maxScore":30,"description":"作品的创意和新颖程度"},{"name":"实用性","code":"PRACTICALITY","weight":0.25,"maxScore":25,"description":"作品的实用价值和应用前景"},{"name":"技术实现","code":"TECHNOLOGY","weight":0.25,"maxScore":25,"description":"技术实现的完整性和先进性"},{"name":"用户体验","code":"USER_EXPERIENCE","weight":0.10,"maxScore":10,"description":"界面设计和用户体验"},{"name":"文档规范","code":"DOCUMENT","weight":0.10,"maxScore":10,"description":"文档完整性和规范性"}]',
'[{"level":"特等奖","code":"SPECIAL","ratio":0.02},{"level":"一等奖","code":"FIRST","ratio":0.08},{"level":"二等奖","code":"SECOND","ratio":0.15},{"level":"三等奖","code":"THIRD","ratio":0.25},{"level":"优秀奖","code":"EXCELLENCE","ratio":0.20}]');

-- 注册信息完成提示
SELECT '数据库初始化完成！' AS message;
SELECT '默认管理员账号: admin / 123456' AS info;
SELECT '默认评委账号: judge1 / 123456, judge2 / 123456, judge3 / 123456' AS info;
SELECT '默认学生账号: student1 / 123456, student2 / 123456' AS info;
