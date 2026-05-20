-- ====================================================
-- 高校社团活动管理系统 - 数据库脚本
-- Database: club_activity
-- ====================================================

SET NAMES utf8mb4;
DROP DATABASE IF EXISTS club_activity;
CREATE DATABASE club_activity DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE club_activity;

-- ====================================================
-- 1. 社团类型表 (club_type) -- must come first (referenced by club_admin, club_info)
-- ====================================================
CREATE TABLE club_type (
    type_id INT NOT NULL AUTO_INCREMENT COMMENT '社团类型编号',
    type_name VARCHAR(50) NOT NULL COMMENT '社团类型名称',
    type_detail VARCHAR(100) NOT NULL COMMENT '社团类型备注',
    PRIMARY KEY (type_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='社团类型表';

-- ====================================================
-- 2. 社团管理员表 (club_admin) -- must come before club_member
-- ====================================================
CREATE TABLE club_admin (
    admin_id VARCHAR(10) NOT NULL COMMENT '社团管理员账号',
    password VARCHAR(60) NOT NULL COMMENT '密码(BCrypt加密)',
    club_type_id INT NOT NULL COMMENT '所管理的社团类型ID',
    club_id VARCHAR(10) NOT NULL COMMENT '所属社团编号',
    admin_name VARCHAR(30) NOT NULL COMMENT '姓名',
    gender TINYINT(1) NOT NULL COMMENT '性别 0-女 1-男',
    age INT NOT NULL COMMENT '年龄',
    phone_num VARCHAR(20) DEFAULT NULL COMMENT '手机号',
    email VARCHAR(50) DEFAULT NULL COMMENT '邮箱',
    avatar VARCHAR(100) DEFAULT NULL COMMENT '头像',
    PRIMARY KEY (admin_id),
    FOREIGN KEY (club_type_id) REFERENCES club_type(type_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='社团管理员表';

-- ====================================================
-- 3. 指导老师表 (advisor) -- must come before club_member
-- ====================================================
CREATE TABLE advisor (
    advisor_id VARCHAR(10) NOT NULL COMMENT '指导老师账号',
    password VARCHAR(60) NOT NULL COMMENT '密码(BCrypt加密)',
    advisor_name VARCHAR(30) NOT NULL COMMENT '姓名',
    gender TINYINT(1) NOT NULL COMMENT '性别 0-女 1-男',
    age INT NOT NULL COMMENT '年龄',
    phone_num VARCHAR(20) DEFAULT NULL COMMENT '手机号',
    email VARCHAR(50) DEFAULT NULL COMMENT '邮箱',
    avatar VARCHAR(100) DEFAULT NULL COMMENT '头像',
    department VARCHAR(30) NOT NULL COMMENT '所属院系',
    club_id VARCHAR(10) NOT NULL COMMENT '所属社团编号',
    PRIMARY KEY (advisor_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='指导老师表';

-- ====================================================
-- 4. 系统管理员表 (admin)
-- ====================================================
CREATE TABLE admin (
    admin_id VARCHAR(10) NOT NULL COMMENT '系统管理员账号',
    password VARCHAR(60) NOT NULL COMMENT '密码(BCrypt加密)',
    admin_name VARCHAR(30) NOT NULL COMMENT '姓名',
    gender TINYINT(1) NOT NULL COMMENT '性别 0-女 1-男',
    age INT NOT NULL COMMENT '年龄',
    phone_num VARCHAR(20) DEFAULT NULL COMMENT '手机号',
    email VARCHAR(50) DEFAULT NULL COMMENT '邮箱',
    avatar VARCHAR(100) DEFAULT NULL COMMENT '头像',
    PRIMARY KEY (admin_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='系统管理员表';

-- ====================================================
-- 5. 社团成员表 (club_member) -- references club_admin and advisor
-- ====================================================
CREATE TABLE club_member (
    member_id VARCHAR(10) NOT NULL COMMENT '成员学号',
    password VARCHAR(60) NOT NULL COMMENT '密码(BCrypt加密)',
    age INT NOT NULL COMMENT '年龄',
    member_name VARCHAR(30) NOT NULL COMMENT '姓名',
    gender TINYINT(1) NOT NULL COMMENT '性别 0-女 1-男',
    phone_num VARCHAR(20) DEFAULT NULL COMMENT '手机号',
    email VARCHAR(50) DEFAULT NULL COMMENT '邮箱',
    avatar VARCHAR(100) DEFAULT NULL COMMENT '头像',
    club_admin_id VARCHAR(10) NOT NULL COMMENT '社团管理员账号',
    advisor_id VARCHAR(10) NOT NULL COMMENT '指导老师账号',
    club_id VARCHAR(10) NOT NULL COMMENT '所属社团编号',
    PRIMARY KEY (member_id),
    FOREIGN KEY (club_admin_id) REFERENCES club_admin(admin_id),
    FOREIGN KEY (advisor_id) REFERENCES advisor(advisor_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='社团成员表';

-- ====================================================
-- 6. 社团信息表 (club_info)
-- ====================================================
CREATE TABLE club_info (
    club_id VARCHAR(10) NOT NULL COMMENT '社团编号',
    type_id INT NOT NULL COMMENT '社团类型ID',
    club_name VARCHAR(50) NOT NULL COMMENT '社团名称',
    max_capacity INT NOT NULL COMMENT '社团最大人数',
    current_capacity INT NOT NULL DEFAULT 0 COMMENT '当前社团人数',
    establish_date DATETIME DEFAULT NULL COMMENT '成立日期',
    description TEXT DEFAULT NULL COMMENT '社团描述',
    PRIMARY KEY (club_id),
    FOREIGN KEY (type_id) REFERENCES club_type(type_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='社团信息表';

-- Add FK constraints that were deferred due to table creation order
ALTER TABLE club_admin ADD CONSTRAINT fk_club_admin_club FOREIGN KEY (club_id) REFERENCES club_info(club_id);
ALTER TABLE advisor ADD CONSTRAINT fk_advisor_club FOREIGN KEY (club_id) REFERENCES club_info(club_id);

-- ====================================================
-- 7. 成员归属表 (member_assignment)
-- ====================================================
CREATE TABLE member_assignment (
    assignment_id VARCHAR(10) NOT NULL COMMENT '归属编号',
    club_id VARCHAR(10) NOT NULL COMMENT '社团编号',
    member_id VARCHAR(10) NOT NULL COMMENT '成员学号',
    role_in_club VARCHAR(20) NOT NULL COMMENT '社团内角色',
    join_time DATETIME DEFAULT NULL COMMENT '加入时间',
    leave_time DATETIME DEFAULT NULL COMMENT '退出时间',
    PRIMARY KEY (assignment_id),
    FOREIGN KEY (club_id) REFERENCES club_info(club_id),
    FOREIGN KEY (member_id) REFERENCES club_member(member_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='成员归属表';

-- ====================================================
-- 8. 活动申请表 (activity_application)
-- ====================================================
CREATE TABLE activity_application (
    application_id INT NOT NULL AUTO_INCREMENT COMMENT '活动申请编号',
    member_name VARCHAR(20) NOT NULL COMMENT '申请人姓名',
    club_id VARCHAR(10) NOT NULL COMMENT '所属社团编号',
    activity_name VARCHAR(50) NOT NULL COMMENT '活动名称',
    title VARCHAR(50) NOT NULL COMMENT '申请标题',
    content TEXT NOT NULL COMMENT '申请内容',
    apply_time DATETIME NOT NULL COMMENT '申请时间',
    PRIMARY KEY (application_id),
    FOREIGN KEY (club_id) REFERENCES club_info(club_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='活动申请表';

-- ====================================================
-- 9. 活动结果表 (activity_result)
-- ====================================================
CREATE TABLE activity_result (
    result_id INT NOT NULL AUTO_INCREMENT COMMENT '活动结果编号',
    application_id INT NOT NULL COMMENT '活动申请编号',
    result_status VARCHAR(20) NOT NULL COMMENT '活动状态',
    finish_time DATETIME NOT NULL COMMENT '活动完成时间',
    result_description TEXT NOT NULL COMMENT '活动情况描述',
    PRIMARY KEY (result_id),
    FOREIGN KEY (application_id) REFERENCES activity_application(application_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='活动结果表';

-- ====================================================
-- 10. 场地审批表 (venue_approval)
-- ====================================================
CREATE TABLE venue_approval (
    approval_id INT NOT NULL AUTO_INCREMENT COMMENT '审批编号',
    member_id VARCHAR(10) NOT NULL COMMENT '申请人学号',
    member_name VARCHAR(30) NOT NULL COMMENT '申请人姓名',
    current_venue VARCHAR(20) NOT NULL COMMENT '当前场地',
    `current_date` VARCHAR(20) NOT NULL COMMENT '当前活动日期',
    target_venue VARCHAR(20) NOT NULL COMMENT '目标场地',
    target_date VARCHAR(20) NOT NULL COMMENT '目标活动日期',
    state ENUM('pending_advisor','pending_admin','approved','rejected') NOT NULL COMMENT '申请状态',
    apply_time VARCHAR(20) NOT NULL COMMENT '申请时间',
    finish_time VARCHAR(20) DEFAULT NULL COMMENT '处理时间',
    advisor_id VARCHAR(10) DEFAULT NULL COMMENT '审核指导老师ID',
    advisor_review_time VARCHAR(20) DEFAULT NULL COMMENT '指导老师审核时间',
    advisor_comment VARCHAR(200) DEFAULT NULL COMMENT '指导老师审核意见',
    admin_id VARCHAR(10) DEFAULT NULL COMMENT '审核管理员ID',
    admin_review_time VARCHAR(20) DEFAULT NULL COMMENT '管理员审核时间',
    admin_comment VARCHAR(200) DEFAULT NULL COMMENT '管理员审核意见',
    PRIMARY KEY (approval_id),
    FOREIGN KEY (member_id) REFERENCES club_member(member_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='场地审批表';

-- ====================================================
-- 11. 活动报名表 (activity_registration)
-- ====================================================
CREATE TABLE activity_registration (
    registration_id INT NOT NULL AUTO_INCREMENT COMMENT '报名编号',
    member_id VARCHAR(10) NOT NULL COMMENT '成员学号',
    member_name VARCHAR(20) NOT NULL COMMENT '成员姓名',
    activity_name VARCHAR(50) NOT NULL COMMENT '活动名称',
    phone_num VARCHAR(20) NOT NULL COMMENT '联系电话',
    club_name VARCHAR(50) NOT NULL COMMENT '社团名称',
    register_time DATETIME NOT NULL COMMENT '报名时间',
    status ENUM('pending','approved','rejected') NOT NULL COMMENT '报名状态',
    club_id VARCHAR(10) NOT NULL COMMENT '社团编号',
    reason VARCHAR(200) NOT NULL COMMENT '报名原因',
    reviewer VARCHAR(20) DEFAULT NULL COMMENT '审核人',
    review_time VARCHAR(20) DEFAULT NULL COMMENT '审核时间',
    review_comment VARCHAR(200) DEFAULT NULL COMMENT '审核意见',
    PRIMARY KEY (registration_id),
    FOREIGN KEY (member_id) REFERENCES club_member(member_id),
    FOREIGN KEY (club_id) REFERENCES club_info(club_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='活动报名表';

-- ====================================================
-- 12. 考勤记录表 (attendance_record)
-- ====================================================
CREATE TABLE attendance_record (
    record_id INT NOT NULL AUTO_INCREMENT COMMENT '考勤记录编号',
    member_id VARCHAR(10) NOT NULL COMMENT '成员学号',
    member_name VARCHAR(20) NOT NULL COMMENT '成员姓名',
    activity_name VARCHAR(50) NOT NULL COMMENT '活动名称',
    attendance_time DATETIME NOT NULL COMMENT '考勤时间',
    status VARCHAR(10) NOT NULL COMMENT '考勤状态',
    reason TEXT DEFAULT NULL COMMENT '缺勤原因',
    remark TEXT DEFAULT NULL COMMENT '备注',
    recorder VARCHAR(20) NOT NULL COMMENT '记录人',
    PRIMARY KEY (record_id),
    FOREIGN KEY (member_id) REFERENCES club_member(member_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='考勤记录表';

-- ====================================================
-- 13. 活动经费表 (activity_budget)
-- ====================================================
CREATE TABLE activity_budget (
    budget_id INT NOT NULL AUTO_INCREMENT COMMENT '经费编号',
    club_id VARCHAR(10) NOT NULL COMMENT '社团编号',
    club_name VARCHAR(50) NOT NULL COMMENT '社团名称',
    month VARCHAR(20) NOT NULL COMMENT '账单月份',
    total_budget DECIMAL(10,2) NOT NULL COMMENT '总预算',
    used_amount DECIMAL(10,2) NOT NULL COMMENT '已用金额',
    remaining DECIMAL(10,2) NOT NULL COMMENT '剩余金额',
    expense_item VARCHAR(100) DEFAULT NULL COMMENT '支出项目',
    expense_amount DECIMAL(10,2) DEFAULT NULL COMMENT '支出金额',
    status ENUM('unpaid','paid') NOT NULL COMMENT '支付状态',
    pay_time DATETIME DEFAULT NULL COMMENT '支付时间',
    recorder VARCHAR(20) NOT NULL COMMENT '记录人',
    record_time DATETIME DEFAULT NULL COMMENT '记录时间',
    PRIMARY KEY (budget_id),
    FOREIGN KEY (club_id) REFERENCES club_info(club_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='活动经费表';

-- ====================================================
-- 14. 公告表 (announcement)
-- ====================================================
CREATE TABLE announcement (
    announcement_id INT NOT NULL AUTO_INCREMENT COMMENT '公告编号',
    title VARCHAR(50) NOT NULL COMMENT '标题',
    announcement_type ENUM('notice','activity','rule') NOT NULL COMMENT '公告类型',
    importance ENUM('high','medium','low') NOT NULL COMMENT '重要程度',
    content TEXT NOT NULL COMMENT '详细内容',
    author VARCHAR(20) DEFAULT NULL COMMENT '发布人',
    release_time DATETIME DEFAULT NULL COMMENT '发布时间',
    PRIMARY KEY (announcement_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='公告表';

-- ====================================================
-- 初始测试数据
-- Passwords are all BCrypt encoded for "123456"
-- ====================================================

-- 社团类型
INSERT INTO club_type (type_id, type_name, type_detail) VALUES
(1, '学术科技类', '学术研究、科技创新相关社团'),
(2, '文化艺术类', '文化艺术、表演相关社团'),
(3, '体育健身类', '体育运动、健身相关社团'),
(4, '志愿服务类', '公益志愿、社会实践相关社团');

-- 社团信息
INSERT INTO club_info (club_id, type_id, club_name, max_capacity, current_capacity, establish_date, description) VALUES
('CLUB001', 1, '计算机协会', 50, 0, '2020-09-01 00:00:00', '计算机技术交流与学习'),
('CLUB002', 2, '音乐社', 40, 0, '2019-03-15 00:00:00', '音乐交流与演出'),
('CLUB003', 3, '篮球社', 35, 0, '2021-01-10 00:00:00', '篮球运动与交流'),
('CLUB004', 4, '志愿者协会', 60, 0, '2018-09-01 00:00:00', '志愿服务与社会实践');

-- 系统管理员 (密码: 123456)
INSERT INTO admin (admin_id, password, admin_name, gender, age, phone_num, email, avatar) VALUES
('ADMIN001', '$2a$10$QRzP9iWZuKQ3wgAIfnOR2eAVZ63HNAJmiREV5gTF6kIHxOjAbaBJO', '系统管理员', 1, 35, '13800000001', 'admin@school.edu.cn', '/avatar/admin.png');

-- 社团管理员 (密码: 123456)
INSERT INTO club_admin (admin_id, password, club_type_id, club_id, admin_name, gender, age, phone_num, email, avatar) VALUES
('CA001', '$2a$10$QRzP9iWZuKQ3wgAIfnOR2eAVZ63HNAJmiREV5gTF6kIHxOjAbaBJO', 1, 'CLUB001', '张管理', 1, 30, '13800000002', 'ca1@school.edu.cn', '/avatar/ca1.png'),
('CA002', '$2a$10$QRzP9iWZuKQ3wgAIfnOR2eAVZ63HNAJmiREV5gTF6kIHxOjAbaBJO', 2, 'CLUB002', '李管理', 0, 28, '13800000003', 'ca2@school.edu.cn', '/avatar/ca2.png');

-- 指导老师 (密码: 123456)
INSERT INTO advisor (advisor_id, password, advisor_name, gender, age, phone_num, email, avatar, department, club_id) VALUES
('ADV001', '$2a$10$QRzP9iWZuKQ3wgAIfnOR2eAVZ63HNAJmiREV5gTF6kIHxOjAbaBJO', '王指导', 1, 45, '13800000004', 'adv1@school.edu.cn', '/avatar/adv1.png', '计算机学院', 'CLUB001'),
('ADV002', '$2a$10$QRzP9iWZuKQ3wgAIfnOR2eAVZ63HNAJmiREV5gTF6kIHxOjAbaBJO', '赵指导', 0, 40, '13800000005', 'adv2@school.edu.cn', '/avatar/adv2.png', '艺术学院', 'CLUB002');

-- 社团成员 (密码: 123456)
INSERT INTO club_member (member_id, password, age, member_name, gender, phone_num, email, avatar, club_admin_id, advisor_id, club_id) VALUES
('2021001', '$2a$10$QRzP9iWZuKQ3wgAIfnOR2eAVZ63HNAJmiREV5gTF6kIHxOjAbaBJO', 20, '张三', 1, '13900000001', 'zs@school.edu.cn', '/avatar/stu1.png', 'CA001', 'ADV001', 'CLUB001'),
('2021002', '$2a$10$QRzP9iWZuKQ3wgAIfnOR2eAVZ63HNAJmiREV5gTF6kIHxOjAbaBJO', 19, '李四', 0, '13900000002', 'ls@school.edu.cn', '/avatar/stu2.png', 'CA001', 'ADV001', 'CLUB001'),
('2021003', '$2a$10$QRzP9iWZuKQ3wgAIfnOR2eAVZ63HNAJmiREV5gTF6kIHxOjAbaBJO', 21, '王五', 1, '13900000003', 'ww@school.edu.cn', '/avatar/stu3.png', 'CA002', 'ADV002', 'CLUB002'),
('2021004', '$2a$10$QRzP9iWZuKQ3wgAIfnOR2eAVZ63HNAJmiREV5gTF6kIHxOjAbaBJO', 20, '赵六', 0, '13900000004', 'zl@school.edu.cn', '/avatar/stu4.png', 'CA002', 'ADV002', 'CLUB002');

-- 成员归属
INSERT INTO member_assignment (assignment_id, club_id, member_id, role_in_club, join_time) VALUES
('AS001', 'CLUB001', '2021001', 'member', '2024-09-01 08:00:00'),
('AS002', 'CLUB001', '2021002', 'member', '2024-09-01 08:00:00'),
('AS003', 'CLUB002', '2021003', 'member', '2024-09-01 08:00:00'),
('AS004', 'CLUB002', '2021004', 'member', '2024-09-01 08:00:00');
