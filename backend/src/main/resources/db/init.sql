-- 在线考试系统 数据库初始化脚本
-- MySQL 8.0
CREATE DATABASE IF NOT EXISTS online_exam DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE online_exam;

-- 1. 用户表
CREATE TABLE IF NOT EXISTS sys_user (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    username VARCHAR(64) NOT NULL COMMENT '登录账号',
    password_hash VARCHAR(128) NOT NULL COMMENT 'BCrypt 密码哈希',
    real_name VARCHAR(64) COMMENT '姓名（测试数据使用虚拟姓名）',
    role VARCHAR(16) NOT NULL DEFAULT 'STUDENT' COMMENT 'ADMIN/TEACHER/STUDENT',
    status TINYINT NOT NULL DEFAULT 1 COMMENT '1启用 0停用',
    deleted TINYINT NOT NULL DEFAULT 0,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    UNIQUE KEY uk_username (username)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 2. 角色表
CREATE TABLE IF NOT EXISTS sys_role (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    role_code VARCHAR(32) NOT NULL UNIQUE COMMENT 'ADMIN/TEACHER/STUDENT',
    role_name VARCHAR(64) NOT NULL,
    deleted TINYINT NOT NULL DEFAULT 0
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 3. 题目分类表
CREATE TABLE IF NOT EXISTS question_category (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(64) NOT NULL,
    parent_id BIGINT NOT NULL DEFAULT 0,
    sort INT NOT NULL DEFAULT 0,
    deleted TINYINT NOT NULL DEFAULT 0,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 4. 题目表（选项以 JSON 存储，避免额外 JOIN，支撑常数级 SQL）
CREATE TABLE IF NOT EXISTS question (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    category_id BIGINT NOT NULL,
    type VARCHAR(16) NOT NULL COMMENT 'SINGLE/MULTI/JUDGE/SUBJECTIVE',
    stem VARCHAR(1000) NOT NULL COMMENT '题干',
    options_json JSON COMMENT '选项 JSON 数组，判断题/主观题为 NULL',
    answer VARCHAR(500) NOT NULL COMMENT '答案：单选A/多选ABD/判断T/F/主观题评分要点',
    analysis VARCHAR(1000) COMMENT '解析',
    score DECIMAL(6,2) NOT NULL DEFAULT 1.00 COMMENT '建议分值',
    stem_md5 CHAR(32) NOT NULL COMMENT '题干 MD5，用于重复题干拦截',
    difficulty TINYINT NOT NULL DEFAULT 3 COMMENT '1易 2中 3难',
    deleted TINYINT NOT NULL DEFAULT 0,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    UNIQUE KEY uk_stem_md5 (stem_md5),
    KEY idx_category (category_id),
    KEY idx_type (type)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 5. 试卷表
CREATE TABLE IF NOT EXISTS paper (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(128) NOT NULL,
    total_score DECIMAL(6,2) NOT NULL COMMENT '设定总分',
    duration_minutes INT NOT NULL COMMENT '考试时长（分钟）',
    status TINYINT NOT NULL DEFAULT 0 COMMENT '0草稿 1发布',
    creator_id BIGINT NOT NULL,
    deleted TINYINT NOT NULL DEFAULT 0,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 6. 试卷-题目关联表
CREATE TABLE IF NOT EXISTS paper_question (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    paper_id BIGINT NOT NULL,
    question_id BIGINT NOT NULL,
    sort INT NOT NULL COMMENT '题序',
    score DECIMAL(6,2) NOT NULL COMMENT '该题分值',
    KEY idx_paper (paper_id),
    UNIQUE KEY uk_paper_question (paper_id, question_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 7. 考试记录表
CREATE TABLE IF NOT EXISTS exam_record (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    paper_id BIGINT NOT NULL,
    user_id BIGINT NOT NULL,
    start_time DATETIME NOT NULL,
    end_time DATETIME NOT NULL COMMENT '应结束时间 = start + duration',
    submit_time DATETIME COMMENT '实际提交时间',
    status VARCHAR(16) NOT NULL DEFAULT 'ONGOING' COMMENT 'ONGOING/SUBMITTED/OVERDUE',
    objective_score DECIMAL(6,2) NOT NULL DEFAULT 0.00,
    subjective_score DECIMAL(6,2) NOT NULL DEFAULT 0.00,
    total_score DECIMAL(6,2) NOT NULL DEFAULT 0.00,
    deleted TINYINT NOT NULL DEFAULT 0,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    UNIQUE KEY uk_paper_user (paper_id, user_id) COMMENT '同一考生不可重复开考（事务 + Redis 锁双保险）',
    KEY idx_paper_score (paper_id, total_score),
    KEY idx_user (user_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 8. 作答明细表
CREATE TABLE IF NOT EXISTS answer_record (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    record_id BIGINT NOT NULL,
    question_id BIGINT NOT NULL,
    user_answer VARCHAR(1000) COMMENT '考生答案',
    correct_answer VARCHAR(500) COMMENT '标准答案快照',
    score DECIMAL(6,2) NOT NULL DEFAULT 0.00,
    is_correct TINYINT NOT NULL DEFAULT 0,
    KEY idx_record (record_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 初始角色
INSERT IGNORE INTO sys_role (role_code, role_name) VALUES
('ADMIN', '管理员'), ('TEACHER', '教师'), ('STUDENT', '学生');

-- 初始账号（密码为 BCrypt("123456")，仅用于本地开发；禁止使用真实学生信息）
INSERT IGNORE INTO sys_user (username, password_hash, real_name, role) VALUES
('admin', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVEFDa', '管理员', 'ADMIN'),
('teacher', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVEFDa', '教师甲', 'TEACHER'),
('student01', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVEFDa', '考生甲', 'STUDENT');

-- 初始题目分类
INSERT IGNORE INTO question_category (id, name, parent_id, sort) VALUES
(1, '计算机基础', 0, 1), (2, 'Java 编程', 0, 2), (3, '数据库', 0, 3),
(4, '计算机网络', 0, 4), (5, '软件工程', 0, 5);

-- 初始题目（四种题型：SINGLE 单选 / MULTI 多选 / JUDGE 判断 / SUBJECTIVE 主观）
-- 答案规范：单选 A-D；多选 ABD；判断题正确=A、错误=B；主观题用 | 分隔评分要点
-- 所有题目均为虚拟教学数据，不含真实学生信息
INSERT IGNORE INTO question (category_id, type, stem, options_json, answer, analysis, score, stem_md5, difficulty) VALUES
(1,'SINGLE','计算机中负责解释和执行指令的部件是？',JSON_ARRAY('运算器','控制器','中央处理器(CPU)','存储器'),'C','CPU 由运算器和控制器组成，负责解释和执行指令。',2.00,MD5('计算机中负责解释和执行指令的部件是？'),1),
(2,'SINGLE','Java 中下列哪个关键字用于定义常量？',JSON_ARRAY('static','final','const','volatile'),'B','final 修饰的变量一旦赋值不可更改。',2.00,MD5('Java 中下列哪个关键字用于定义常量？'),1),
(2,'MULTI','以下哪些是 Java 的基本数据类型？',JSON_ARRAY('int','String','boolean','double'),'ACD','String 是引用类型，其余为基本类型。',3.00,MD5('以下哪些是 Java 的基本数据类型？'),2),
(3,'JUDGE','关系数据库中，主键允许为空值。',JSON_ARRAY('正确','错误'),'B','主键必须唯一且非空。',2.00,MD5('关系数据库中，主键允许为空值。'),1),
(3,'SINGLE','SQL 中用于查询数据的语句是？',JSON_ARRAY('INSERT','UPDATE','SELECT','DELETE'),'C','SELECT 用于数据查询。',2.00,MD5('SQL 中用于查询数据的语句是？'),1),
(4,'SINGLE','TCP 协议工作在 OSI 模型的哪一层？',JSON_ARRAY('网络层','传输层','会话层','应用层'),'B','TCP 是传输层协议。',2.00,MD5('TCP 协议工作在 OSI 模型的哪一层？'),2),
(4,'MULTI','以下属于网络层协议的有？',JSON_ARRAY('IP','ICMP','HTTP','ARP'),'ABD','HTTP 属于应用层协议。',3.00,MD5('以下属于网络层协议的有？'),2),
(5,'JUDGE','软件的生命周期包括需求分析、设计、编码、测试和维护。',JSON_ARRAY('正确','错误'),'A','这是软件生命周期的基本阶段划分。',2.00,MD5('软件的生命周期包括需求分析、设计、编码、测试和维护。'),1),
(2,'SINGLE','Spring Boot 默认的内置 Web 服务器是？',JSON_ARRAY('Tomcat','Jetty','Undertow','Netty'),'A','spring-boot-starter-web 默认集成 Tomcat。',2.00,MD5('Spring Boot 默认的内置 Web 服务器是？'),2),
(5,'SUBJECTIVE','简述面向对象编程的三大基本特性。',NULL,'封装|继承|多态','封装隐藏内部细节，继承实现代码复用，多态支持同一接口不同实现。',10.00,MD5('简述面向对象编程的三大基本特性。'),3),
(1,'SINGLE','1 字节(Byte)等于多少位(bit)？',JSON_ARRAY('4','8','16','32'),'B','1 Byte = 8 bit。',2.00,MD5('1 字节(Byte)等于多少位(bit)？'),1),
(3,'SINGLE','MySQL 中用于创建索引的语句是？',JSON_ARRAY('CREATE INDEX','MAKE INDEX','NEW INDEX','ADD KEY'),'A','MySQL 使用 CREATE INDEX 创建索引。',2.00,MD5('MySQL 中用于创建索引的语句是？'),2),
(1,'MULTI','以下属于操作系统的有？',JSON_ARRAY('Windows','Linux','MySQL','macOS'),'ABD','MySQL 是数据库管理系统。',3.00,MD5('以下属于操作系统的有？'),1),
(4,'JUDGE','IP 地址 127.0.0.1 表示本机回环地址。',JSON_ARRAY('正确','错误'),'A','127.0.0.1 是本地回环地址。',2.00,MD5('IP 地址 127.0.0.1 表示本机回环地址。'),1),
(2,'SINGLE','下列哪个集合类允许存放 null 键？',JSON_ARRAY('HashMap','Hashtable','TreeMap','ConcurrentHashMap'),'A','HashMap 允许一个 null 键。',2.00,MD5('下列哪个集合类允许存放 null 键？'),3),
(4,'SINGLE','在计算机网络中，负责路径选择和数据包转发的设备是？',JSON_ARRAY('交换机','路由器','集线器','网卡'),'B','路由器工作在网络层，负责路径选择与数据包转发。',2.00,MD5('在计算机网络中，负责路径选择和数据包转发的设备是？'),1),
(2,'SINGLE','下列哪一项不是面向对象的三大基本特征？',JSON_ARRAY('封装','继承','多态','递归'),'D','面向对象三大特征是封装、继承、多态；递归是算法概念。',2.00,MD5('下列哪一项不是面向对象的三大基本特征？'),2),
(3,'SINGLE','在关系数据库中，用于保证实体完整性的约束是？',JSON_ARRAY('主键约束','外键约束','检查约束','默认值约束'),'A','主键约束保证实体完整性，外键保证参照完整性。',2.00,MD5('在关系数据库中，用于保证实体完整性的约束是？'),2),
(1,'MULTI','以下哪些属于计算机硬件？',JSON_ARRAY('CPU','内存','操作系统','硬盘'),'ABD','操作系统是系统软件，其余为硬件。',3.00,MD5('以下哪些属于计算机硬件？'),1),
(2,'MULTI','以下哪些是 Java 中的引用类型？',JSON_ARRAY('类','接口','数组','int'),'ABC','int 是基本数据类型，类、接口、数组为引用类型。',3.00,MD5('以下哪些是 Java 中的引用类型？'),2),
(3,'MULTI','以下哪些是关系型数据库？',JSON_ARRAY('MySQL','PostgreSQL','Oracle','Redis'),'ABC','Redis 是键值型非关系数据库。',3.00,MD5('以下哪些是关系型数据库？'),1),
(5,'MULTI','以下哪些属于软件开发生命周期阶段？',JSON_ARRAY('需求分析','系统设计','编码实现','硬件采购'),'ABC','硬件采购不属于软件生命周期标准阶段。',3.00,MD5('以下哪些属于软件开发生命周期阶段？'),1),
(1,'JUDGE','栈是一种先进先出（FIFO）的数据结构。',JSON_ARRAY('正确','错误'),'B','栈是后进先出（LIFO），队列才是先进先出。',2.00,MD5('栈是一种先进先出（FIFO）的数据结构。'),1),
(2,'JUDGE','在 Java 中，String 对象一旦创建其内容不可改变。',JSON_ARRAY('正确','错误'),'A','String 是不可变对象。',2.00,MD5('在 Java 中，String 对象一旦创建其内容不可改变。'),2),
(3,'JUDGE','数据库事务具有原子性、一致性、隔离性、持久性四个特性。',JSON_ARRAY('正确','错误'),'A','即事务的 ACID 四大特性。',2.00,MD5('数据库事务具有原子性、一致性、隔离性、持久性四个特性。'),1),
(4,'JUDGE','TCP 是面向连接的可靠传输协议。',JSON_ARRAY('正确','错误'),'A','TCP 面向连接且提供可靠传输，UDP 为无连接不可靠传输。',2.00,MD5('TCP 是面向连接的可靠传输协议。'),1),
(3,'SUBJECTIVE','简述数据库索引的作用及其代价。',NULL,'提高查询速度|占用额外存储空间|降低写入性能','索引类似书的目录，可加速查询，但会占用额外空间并拖慢写入。',5.00,MD5('简述数据库索引的作用及其代价。'),2),
(5,'SUBJECTIVE','简述单元测试在软件开发中的作用。',NULL,'验证代码正确性|及早发现缺陷|便于回归测试','单元测试验证最小功能单元的正确性，能早期发现缺陷并支撑回归测试。',5.00,MD5('简述单元测试在软件开发中的作用。'),2),
(4,'SUBJECTIVE','简述 HTTP 协议中 GET 与 POST 请求的主要区别。',NULL,'GET参数在URL|POST参数在请求体|GET用于查询|POST用于提交','GET 参数附在 URL 后多用于查询，POST 参数放在请求体中多用于提交数据。',5.00,MD5('简述 HTTP 协议中 GET 与 POST 请求的主要区别。'),2),
(2,'SUBJECTIVE','简述面向对象中封装的意义。',NULL,'隐藏内部实现|提供统一接口|提高安全性','封装隐藏对象内部细节，仅对外暴露统一接口，降低耦合、提高安全性。',5.00,MD5('简述面向对象中封装的意义。'),2),
(1,'SINGLE','在操作系统中，负责管理内存资源的模块是？',JSON_ARRAY('内存管理','进程调度','文件系统','设备管理'),'A','内存管理模块负责内存的分配与回收。',2.00,'e7b303ff0365fa682660b6c4f3c22241',2),
(2,'SINGLE','Java 中用于创建对象的关键字是？',JSON_ARRAY('new','create','make','instance'),'A','new 关键字用于实例化对象并调用构造方法。',2.00,'e417c84ffa5239a87edf8c6e0d3cc1ce',1),
(3,'SINGLE','SQL 中对查询结果进行排序的子句是？',JSON_ARRAY('GROUP BY','ORDER BY','WHERE','HAVING'),'B','ORDER BY 用于对结果集排序，默认为升序。',2.00,'3f5b88e46dad6f450b456e8bd4c5ff5c',1),
(1,'MULTI','以下属于计算机输入设备的有？',JSON_ARRAY('键盘','鼠标','显示器','扫描仪'),'ABD','显示器是输出设备，其余为输入设备。',3.00,'5b6e911fcc75b225bad0bea6a0fbc4f3',1),
(2,'MULTI','以下哪些是 Java 中的访问修饰符？',JSON_ARRAY('public','private','protected','friend'),'ABC','Java 访问修饰符有 public/protected/private/default，无 friend。',3.00,'3fb609da4df3125434d016dc1b858fd0',2),
(5,'MULTI','以下属于软件测试阶段的有？',JSON_ARRAY('单元测试','集成测试','系统测试','需求分析'),'ABC','需求分析不属于测试阶段，测试阶段含单元/集成/系统/验收测试。',3.00,'c12353611b18f84969910a46ff1b0050',2),
(1,'JUDGE','二进制数 1010 对应的十进制数是 10。',JSON_ARRAY('正确','错误'),'A','1×8+0×4+1×2+0×1=10。',2.00,'280431f703d8dee64af6fd614de0e083',1),
(3,'JUDGE','在 SQL 中，WHERE 子句用于过滤分组后的结果。',JSON_ARRAY('正确','错误'),'B','WHERE 过滤分组前的行，HAVING 过滤分组后的结果。',2.00,'bb8185815ed8df63eb016159fcba3cc2',2),
(4,'JUDGE','HTTP 协议默认使用的端口号是 80。',JSON_ARRAY('正确','错误'),'A','HTTP 默认端口 80，HTTPS 默认端口 443。',2.00,'4071c9165333d48bc60ed70efab377d6',1),
(5,'SUBJECTIVE','简述瀑布模型的主要阶段及其特点。',NULL,'需求分析|系统设计|编码实现|测试维护','瀑布模型阶段线性顺序推进，各阶段有明确的里程碑与文档产出。',5.00,'284e5380303d0840e95fe2018d7b3fa3',2),
(2,'SUBJECTIVE','简述 Java 中异常处理的 try-catch-finally 机制。',NULL,'try捕获异常|catch处理异常|finally必执行','try 块放置可能异常的代码，catch 捕获并处理，finally 无论是否异常都会执行。',5.00,'95cad430fccfd75b330e065c312cd38c',2),
(3,'SUBJECTIVE','简述数据库范式的目的及第一范式的要求。',NULL,'减少数据冗余|避免插入删除异常|属性不可再分','范式用于减少冗余、避免异常；第一范式要求每个属性都是不可再分的原子值。',5.00,'a9bb82e32f902649d82058ffd20021d0',2);
