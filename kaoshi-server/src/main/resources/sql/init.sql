-- 创建数据库
CREATE DATABASE IF NOT EXISTS kaoshi DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;

USE kaoshi;

-- ----------------------------
-- 1. 用户表
-- ----------------------------
DROP TABLE IF EXISTS sys_user;
CREATE TABLE sys_user (
    id BIGINT(20) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    username VARCHAR(50) NOT NULL COMMENT '用户名',
    password VARCHAR(255) NOT NULL COMMENT '密码',
    nickname VARCHAR(50) DEFAULT NULL COMMENT '昵称',
    email VARCHAR(100) DEFAULT NULL COMMENT '邮箱',
    phone VARCHAR(20) DEFAULT NULL COMMENT '手机号',
    avatar VARCHAR(255) DEFAULT NULL COMMENT '头像',
    status TINYINT(1) DEFAULT 1 COMMENT '状态 1:正常 0:禁用',
    deleted TINYINT(1) DEFAULT 0 COMMENT '删除标志 1:已删除 0:未删除',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (id),
    UNIQUE KEY uk_username (username)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户表';

-- ----------------------------
-- 2. 角色表
-- ----------------------------
DROP TABLE IF EXISTS sys_role;
CREATE TABLE sys_role (
    id BIGINT(20) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    role_name VARCHAR(50) NOT NULL COMMENT '角色名称',
    role_code VARCHAR(50) NOT NULL COMMENT '角色编码',
    description VARCHAR(255) DEFAULT NULL COMMENT '角色描述',
    sort INT(11) DEFAULT 0 COMMENT '排序',
    status TINYINT(1) DEFAULT 1 COMMENT '状态 1:正常 0:禁用',
    deleted TINYINT(1) DEFAULT 0 COMMENT '删除标志 1:已删除 0:未删除',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (id),
    UNIQUE KEY uk_role_code (role_code)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='角色表';

-- ----------------------------
-- 3. 菜单表
-- ----------------------------
DROP TABLE IF EXISTS sys_menu;
CREATE TABLE sys_menu (
    id BIGINT(20) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    parent_id BIGINT(20) DEFAULT 0 COMMENT '父菜单ID',
    menu_name VARCHAR(50) NOT NULL COMMENT '菜单名称',
    path VARCHAR(255) DEFAULT NULL COMMENT '路由路径',
    component VARCHAR(255) DEFAULT NULL COMMENT '组件路径',
    permission VARCHAR(255) DEFAULT NULL COMMENT '权限标识',
    menu_type TINYINT(1) DEFAULT 1 COMMENT '菜单类型 1:目录 2:菜单 3:按钮',
    icon VARCHAR(100) DEFAULT NULL COMMENT '图标',
    sort INT(11) DEFAULT 0 COMMENT '排序',
    visible TINYINT(1) DEFAULT 1 COMMENT '是否显示 1:显示 0:隐藏',
    deleted TINYINT(1) DEFAULT 0 COMMENT '删除标志 1:已删除 0:未删除',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='菜单表';

-- ----------------------------
-- 4. 用户角色关联表
-- ----------------------------
DROP TABLE IF EXISTS sys_user_role;
CREATE TABLE sys_user_role (
    id BIGINT(20) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    user_id BIGINT(20) NOT NULL COMMENT '用户ID',
    role_id BIGINT(20) NOT NULL COMMENT '角色ID',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (id),
    UNIQUE KEY uk_user_role (user_id, role_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户角色关联表';

-- ----------------------------
-- 5. 角色菜单关联表
-- ----------------------------
DROP TABLE IF EXISTS sys_role_menu;
CREATE TABLE sys_role_menu (
    id BIGINT(20) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    role_id BIGINT(20) NOT NULL COMMENT '角色ID',
    menu_id BIGINT(20) NOT NULL COMMENT '菜单ID',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (id),
    UNIQUE KEY uk_role_menu (role_id, menu_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='角色菜单关联表';

-- ----------------------------
-- 6. 试题表
-- ----------------------------
DROP TABLE IF EXISTS question;
CREATE TABLE question (
    id BIGINT(20) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    question_type VARCHAR(20) NOT NULL COMMENT '题目类型：SINGLE单选，MULTIPLE多选，FILL填空，JUDGE判断',
    question_text TEXT NOT NULL COMMENT '题目内容',
    options TEXT COMMENT '选项（JSON格式，单选/多选题用）',
    answer TEXT NOT NULL COMMENT '参考答案',
    analysis TEXT COMMENT '题目解析',
    score INT(11) DEFAULT 2 COMMENT '默认分值',
    is_used TINYINT(1) DEFAULT 0 COMMENT '是否被试卷使用 1:是 0:否',
    deleted TINYINT(1) DEFAULT 0 COMMENT '删除标志 1:已删除 0:未删除',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='试题表';

-- ----------------------------
-- 7. 试卷表
-- ----------------------------
DROP TABLE IF EXISTS exam_paper;
CREATE TABLE exam_paper (
    id BIGINT(20) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    paper_name VARCHAR(100) NOT NULL COMMENT '试卷名称',
    total_score INT(11) NOT NULL COMMENT '试卷总分',
    duration INT(11) NOT NULL COMMENT '考试时长（分钟）',
    status TINYINT(1) DEFAULT 0 COMMENT '状态 0:未发布 1:已发布',
    description VARCHAR(500) DEFAULT NULL COMMENT '试卷描述',
    deleted TINYINT(1) DEFAULT 0 COMMENT '删除标志 1:已删除 0:未删除',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='试卷表';

-- ----------------------------
-- 8. 试卷试题关联表
-- ----------------------------
DROP TABLE IF EXISTS exam_paper_question;
CREATE TABLE exam_paper_question (
    id BIGINT(20) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    paper_id BIGINT(20) NOT NULL COMMENT '试卷ID',
    question_id BIGINT(20) NOT NULL COMMENT '试题ID',
    sort INT(11) DEFAULT 0 COMMENT '题目顺序',
    question_score INT(11) NOT NULL COMMENT '该题在试卷中的分值',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (id),
    KEY idx_paper_id (paper_id),
    KEY idx_question_id (question_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='试卷试题关联表';

-- ----------------------------
-- 9. 考试记录表
-- ----------------------------
DROP TABLE IF EXISTS exam_record;
CREATE TABLE exam_record (
    id BIGINT(20) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    paper_id BIGINT(20) NOT NULL COMMENT '试卷ID',
    user_id BIGINT(20) NOT NULL COMMENT '考生ID',
    start_time DATETIME DEFAULT NULL COMMENT '开始考试时间',
    end_time DATETIME DEFAULT NULL COMMENT '结束考试时间',
    total_score INT(11) DEFAULT 0 COMMENT '实际得分',
    total_time INT(11) DEFAULT 0 COMMENT '实际用时（秒）',
    status TINYINT(1) DEFAULT 0 COMMENT '状态 0:未开始 1:考试中 2:已提交 3:已批改',
    deleted TINYINT(1) DEFAULT 0 COMMENT '删除标志 1:已删除 0:未删除',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (id),
    KEY idx_paper_id (paper_id),
    KEY idx_user_id (user_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='考试记录表';

-- ----------------------------
-- 10. 考试答案表
-- ----------------------------
DROP TABLE IF EXISTS exam_answer;
CREATE TABLE exam_answer (
    id BIGINT(20) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    record_id BIGINT(20) NOT NULL COMMENT '考试记录ID',
    question_id BIGINT(20) NOT NULL COMMENT '试题ID',
    user_answer TEXT COMMENT '考生答案',
    correct_answer TEXT COMMENT '正确答案',
    score INT(11) DEFAULT 0 COMMENT '该题得分',
    is_correct TINYINT(1) DEFAULT 0 COMMENT '是否正确 1:正确 0:错误（填空题为空，需要老师批改）',
    is_marked TINYINT(1) DEFAULT 0 COMMENT '是否已批改 1:已批改 0:未批改（针对填空题）',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (id),
    KEY idx_record_id (record_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='考试答案表';

-- ----------------------------
-- 初始化数据
-- ----------------------------

-- 插入超级管理员角色
INSERT INTO sys_role (id, role_name, role_code, description, sort, status) VALUES
(1, '超级管理员', 'SUPER_ADMIN', '拥有系统所有权限', 1, 1),
(2, '普通管理员', 'ADMIN', '拥有部分管理权限', 2, 1),
(3, '教师', 'TEACHER', '可以出卷和批改试卷', 3, 1),
(4, '学生', 'STUDENT', '可以参加考试', 4, 1);

-- 插入超级管理员用户（密码123456，明文存储）
INSERT INTO sys_user (id, username, password, nickname, status) VALUES
(1, 'admin', '123456', '超级管理员', 1);

-- 用户角色关联
INSERT INTO sys_user_role (user_id, role_id) VALUES (1, 1);

-- 插入菜单数据
INSERT INTO sys_menu (id, parent_id, menu_name, path, component, permission, menu_type, icon, sort, visible) VALUES
-- 权限管理模块
(1, 0, '系统管理', '/system', NULL, NULL, 1, 'Setting', 1, 1),
(2, 1, '用户管理', '/system/user', 'system/user/index', 'system:user:view', 2, 'User', 1, 1),
(3, 1, '角色管理', '/system/role', 'system/role/index', 'system:role:view', 2, 'UserFilled', 2, 1),
(4, 1, '菜单管理', '/system/menu', 'system/menu/index', 'system:menu:view', 2, 'Menu', 3, 1),

-- 用户管理按钮
(5, 2, '用户查询', NULL, NULL, 'system:user:query', 3, NULL, 1, 0),
(6, 2, '用户新增', NULL, NULL, 'system:user:add', 3, NULL, 2, 0),
(7, 2, '用户修改', NULL, NULL, 'system:user:edit', 3, NULL, 3, 0),
(8, 2, '用户删除', NULL, NULL, 'system:user:delete', 3, NULL, 4, 0),
(9, 2, '用户分配角色', NULL, NULL, 'system:user:role', 3, NULL, 5, 0),

-- 角色管理按钮
(10, 3, '角色查询', NULL, NULL, 'system:role:query', 3, NULL, 1, 0),
(11, 3, '角色新增', NULL, NULL, 'system:role:add', 3, NULL, 2, 0),
(12, 3, '角色修改', NULL, NULL, 'system:role:edit', 3, NULL, 3, 0),
(13, 3, '角色删除', NULL, NULL, 'system:role:delete', 3, NULL, 4, 0),
(14, 3, '角色分配权限', NULL, NULL, 'system:role:permission', 3, NULL, 5, 0),

-- 菜单管理按钮
(15, 4, '菜单查询', NULL, NULL, 'system:menu:query', 3, NULL, 1, 0),
(16, 4, '菜单新增', NULL, NULL, 'system:menu:add', 3, NULL, 2, 0),
(17, 4, '菜单修改', NULL, NULL, 'system:menu:edit', 3, NULL, 3, 0),
(18, 4, '菜单删除', NULL, NULL, 'system:menu:delete', 3, NULL, 4, 0),

-- 试卷管理模块
(19, 0, '试卷管理', '/paper', NULL, NULL, 1, 'Document', 2, 1),
(20, 19, '试卷管理', '/paper/manage', 'paper/manage/index', 'paper:manage:view', 2, 'DocumentCopy', 1, 1),
(21, 19, '试题管理', '/paper/question', 'paper/question/index', 'paper:question:view', 2, 'EditPen', 2, 1),

-- 试卷管理按钮
(22, 20, '试卷查询', NULL, NULL, 'paper:manage:query', 3, NULL, 1, 0),
(23, 20, '试卷新增', NULL, NULL, 'paper:manage:add', 3, NULL, 2, 0),
(24, 20, '试卷修改', NULL, NULL, 'paper:manage:edit', 3, NULL, 3, 0),
(25, 20, '试卷删除', NULL, NULL, 'paper:manage:delete', 3, NULL, 4, 0),
(26, 20, '试卷发布', NULL, NULL, 'paper:manage:publish', 3, NULL, 5, 0),

-- 试题管理按钮
(27, 21, '试题查询', NULL, NULL, 'paper:question:query', 3, NULL, 1, 0),
(28, 21, '试题新增', NULL, NULL, 'paper:question:add', 3, NULL, 2, 0),
(29, 21, '试题修改', NULL, NULL, 'paper:question:edit', 3, NULL, 3, 0),
(30, 21, '试题删除', NULL, NULL, 'paper:question:delete', 3, NULL, 4, 0),

-- 考试管理模块
(31, 0, '考试管理', '/exam', NULL, NULL, 1, 'DataLine', 3, 1),
(32, 31, '考试试卷', '/exam/paper', 'exam/paper/index', 'exam:paper:view', 2, 'Reading', 1, 1),
(33, 31, '考试结果', '/exam/result', 'exam/result/index', 'exam:result:view', 2, 'DataAnalysis', 2, 1),

-- 考试试卷按钮
(34, 32, '考试试卷查询', NULL, NULL, 'exam:paper:query', 3, NULL, 1, 0),
(35, 32, '开始考试', NULL, NULL, 'exam:paper:start', 3, NULL, 2, 0),
(36, 32, '提交试卷', NULL, NULL, 'exam:paper:submit', 3, NULL, 3, 0),

-- 考试结果按钮
(37, 33, '考试结果查询', NULL, NULL, 'exam:result:query', 3, NULL, 1, 0),
(38, 33, '批改试卷', NULL, NULL, 'exam:result:mark', 3, NULL, 2, 0),
(39, 33, '查看详情', NULL, NULL, 'exam:result:detail', 3, NULL, 3, 0);

-- 超级管理员角色拥有所有菜单
INSERT INTO sys_role_menu (role_id, menu_id)
SELECT 1, id FROM sys_menu;

-- 教师角色权限（试卷管理和考试管理部分权限）
INSERT INTO sys_role_menu (role_id, menu_id) VALUES
(3, 19), (3, 20), (3, 21),
(3, 22), (3, 23), (3, 24), (3, 25), (3, 26),
(3, 27), (3, 28), (3, 29), (3, 30),
(3, 31), (3, 32), (3, 33),
(3, 34), (3, 37), (3, 38), (3, 39);

-- 学生角色权限
INSERT INTO sys_role_menu (role_id, menu_id) VALUES
(4, 31), (4, 32), (4, 33),
(4, 34), (4, 35), (4, 36), (4, 37), (4, 39);
