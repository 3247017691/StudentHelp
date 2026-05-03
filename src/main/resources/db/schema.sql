CREATE DATABASE IF NOT EXISTS study_helper CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;

USE study_helper;

DROP TABLE IF EXISTS learning_record;
DROP TABLE IF EXISTS wrong_question;
DROP TABLE IF EXISTS study_plan;
DROP TABLE IF EXISTS learning_material;
DROP TABLE IF EXISTS user;

CREATE TABLE user (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    username VARCHAR(50) NOT NULL,
    password VARCHAR(255) NOT NULL,
    nickname VARCHAR(50) DEFAULT NULL,
    email VARCHAR(100) DEFAULT NULL,
    avatar VARCHAR(255) DEFAULT NULL,
    role VARCHAR(20) NOT NULL DEFAULT 'user',
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    UNIQUE KEY uk_username (username),
    INDEX idx_email (email)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='用户表';

CREATE TABLE study_plan (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id BIGINT NOT NULL,
    title VARCHAR(100) NOT NULL,
    subject VARCHAR(50) NOT NULL,
    target_minutes INT NOT NULL,
    completed_minutes INT NOT NULL DEFAULT 0,
    status TINYINT NOT NULL DEFAULT 0 COMMENT '0=未开始 1=进行中 2=已完成',
    plan_date DATE NOT NULL,
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_plan_user (user_id),
    INDEX idx_plan_date (plan_date),
    INDEX idx_plan_status (status),
    CONSTRAINT fk_plan_user FOREIGN KEY (user_id) REFERENCES user(id) ON DELETE CASCADE,
    CONSTRAINT chk_plan_status CHECK (status IN (0, 1, 2)),
    CONSTRAINT chk_plan_minutes CHECK (target_minutes > 0 AND completed_minutes >= 0 AND completed_minutes <= target_minutes)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='学习计划表';

CREATE TABLE wrong_question (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id BIGINT NOT NULL,
    subject VARCHAR(50) NOT NULL,
    question_text TEXT NOT NULL,
    wrong_answer TEXT NOT NULL,
    correct_answer TEXT NOT NULL,
    error_reason TEXT DEFAULT NULL,
    tags VARCHAR(255) DEFAULT NULL,
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_wrong_user (user_id),
    INDEX idx_wrong_subject (subject),
    INDEX idx_wrong_create_time (create_time),
    CONSTRAINT fk_wrong_user FOREIGN KEY (user_id) REFERENCES user(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='错题本表';

CREATE TABLE learning_record (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    plan_id BIGINT DEFAULT NULL,
    user_id BIGINT NOT NULL,
    subject VARCHAR(50) NOT NULL,
    duration INT NOT NULL,
    record_date DATE NOT NULL,
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_record_plan (plan_id),
    INDEX idx_record_user_date (user_id, record_date),
    CONSTRAINT fk_record_plan FOREIGN KEY (plan_id) REFERENCES study_plan(id) ON DELETE SET NULL,
    CONSTRAINT fk_record_user FOREIGN KEY (user_id) REFERENCES user(id) ON DELETE CASCADE,
    CONSTRAINT chk_record_duration CHECK (duration > 0)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='学习记录表';

CREATE TABLE learning_material (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    title VARCHAR(100) NOT NULL,
    subject VARCHAR(50) NOT NULL,
    content TEXT DEFAULT NULL,
    url VARCHAR(255) DEFAULT NULL,
    tags VARCHAR(255) NOT NULL,
    difficulty VARCHAR(20) DEFAULT 'medium',
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_material_subject (subject),
    INDEX idx_material_tags (tags(100)),
    CONSTRAINT chk_material_difficulty CHECK (difficulty IN ('easy', 'medium', 'hard'))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='学习资料表';

INSERT INTO learning_material (title, subject, content, url, tags, difficulty) VALUES
('二次函数基础训练', '数学', '系统复习二次函数图像、性质与求根方法。', 'https://example.com/math/quadratic-basic', '二次函数,求根,图像', 'easy'),
('二次函数提升题', '数学', '围绕二次函数最值与综合题进行训练。', 'https://example.com/math/quadratic-advanced', '二次函数,最值,综合', 'hard'),
('函数零点专题', '数学', '掌握函数零点与方程根的联系。', 'https://example.com/math/root-topic', '求根,零点,方程', 'medium'),
('英语阅读理解技巧', '英语', '提升定位、推断和主旨概括能力。', 'https://example.com/english/reading', '阅读理解,主旨,推断', 'medium'),
('英语高频单词记忆', '英语', '常见考试高频词汇整理与记忆方法。', 'https://example.com/english/words', '单词,记忆,词汇', 'easy'),
('Java 集合框架入门', '编程', '讲解 List、Set、Map 等核心集合。', 'https://example.com/programming/collections', '集合,Java,Map', 'easy'),
('Java 多线程核心', '编程', '线程创建、同步与线程池基础。', 'https://example.com/programming/thread', '多线程,线程池,同步', 'medium'),
('SQL 查询专项练习', '编程', '覆盖基础查询、分组、连接与子查询。', 'https://example.com/programming/sql', 'SQL,查询,分组', 'medium'),
('MySQL 索引与优化', '编程', '学习索引原理与常见 SQL 优化方式。', 'https://example.com/programming/mysql-index', 'SQL,MySQL,索引', 'hard'),
('英语语法综合练习', '英语', '覆盖时态、从句与常见语法错误。', 'https://example.com/english/grammar', '语法,从句,时态', 'medium');
