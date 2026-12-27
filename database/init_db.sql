-- =====================================================================
-- 高校实验室设备预约与使用管理系统 - 数据库初始化脚本
-- 数据库：lab_system（utf8mb4）
-- 说明：仅建表 + 实验室/分类/设备种子数据；用户账号由后端首次启动时自动创建
-- =====================================================================

CREATE DATABASE IF NOT EXISTS lab_system DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci;
USE lab_system;

DROP TABLE IF EXISTS operation_log;
DROP TABLE IF EXISTS repair_process;
DROP TABLE IF EXISTS repair_order;
DROP TABLE IF EXISTS usage_record;
DROP TABLE IF EXISTS reservation;
DROP TABLE IF EXISTS device_open_slot;
DROP TABLE IF EXISTS device;
DROP TABLE IF EXISTS device_category;
DROP TABLE IF EXISTS lab;
DROP TABLE IF EXISTS notice;
DROP TABLE IF EXISTS sys_user;
DROP TABLE IF EXISTS spark_analysis;

-- 1. 用户表
CREATE TABLE sys_user (
    id          BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键',
    username    VARCHAR(32)  NOT NULL COMMENT '登录账号',
    password    VARCHAR(64)  NOT NULL COMMENT 'BCrypt加密密码',
    real_name   VARCHAR(20)  NOT NULL COMMENT '真实姓名',
    user_no     VARCHAR(20)  NULL COMMENT '学号/工号',
    phone       VARCHAR(11)  NULL COMMENT '电话',
    email       VARCHAR(50)  NULL COMMENT '邮箱',
    role        TINYINT      NOT NULL DEFAULT 0 COMMENT '0学生 1实验室管理员 2教师',
    status      TINYINT      NOT NULL DEFAULT 1 COMMENT '0禁用 1正常',
    create_time DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (id),
    UNIQUE KEY uk_username (username)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户表';

-- 2. 实验室表
CREATE TABLE lab (
    id           BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键',
    name         VARCHAR(50)  NOT NULL COMMENT '实验室名称',
    location     VARCHAR(100) NOT NULL COMMENT '楼栋/位置',
    manager_name VARCHAR(20)  NULL COMMENT '负责人',
    description  VARCHAR(255) NULL COMMENT '备注',
    status       TINYINT      NOT NULL DEFAULT 1 COMMENT '0停用 1启用',
    create_time  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    update_time  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='实验室表';

-- 3. 设备分类表
CREATE TABLE device_category (
    id          BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键',
    name        VARCHAR(50)  NOT NULL COMMENT '分类名',
    description VARCHAR(255) NULL COMMENT '说明',
    create_time DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='设备分类表';

-- 4. 设备台账表
CREATE TABLE device (
    id            BIGINT        NOT NULL AUTO_INCREMENT COMMENT '主键',
    device_no     VARCHAR(32)   NOT NULL COMMENT '设备编号',
    name          VARCHAR(100)  NOT NULL COMMENT '设备名称',
    category_id   BIGINT        NULL COMMENT '分类ID',
    lab_id        BIGINT        NULL COMMENT '所属实验室ID',
    model         VARCHAR(100)  NULL COMMENT '型号',
    spec          VARCHAR(255)  NULL COMMENT '规格参数',
    manufacturer  VARCHAR(100)  NULL COMMENT '厂商',
    purchase_date DATE          NULL COMMENT '购置日期',
    price         DECIMAL(12,2) NULL COMMENT '单价',
    location      VARCHAR(100)  NULL COMMENT '存放位置',
    status        TINYINT       NOT NULL DEFAULT 0 COMMENT '0可用 1维修中 2报废',
    description   VARCHAR(500)  NULL COMMENT '说明',
    create_time   DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP,
    update_time   DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    UNIQUE KEY uk_device_no (device_no),
    KEY idx_category (category_id),
    KEY idx_lab (lab_id),
    KEY idx_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='设备台账表';

-- 5. 设备开放时段表（加分，可选）
CREATE TABLE device_open_slot (
    id         BIGINT      NOT NULL AUTO_INCREMENT COMMENT '主键',
    device_id  BIGINT      NOT NULL COMMENT '设备ID',
    start_date DATE        NOT NULL COMMENT '开放起始日',
    end_date   DATE        NOT NULL COMMENT '开放结束日',
    week_days  VARCHAR(20) NOT NULL COMMENT '开放星期，如1,2,3,4,5',
    open_time  TIME        NOT NULL COMMENT '开放开始时间',
    close_time TIME        NOT NULL COMMENT '开放结束时间',
    status     TINYINT     NOT NULL DEFAULT 1 COMMENT '0停用 1启用',
    remark     VARCHAR(255) NULL COMMENT '备注',
    create_time DATETIME   NOT NULL DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME   NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    KEY idx_device_date (device_id, start_date, end_date)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='设备开放时段表';

-- 6. 预约表
CREATE TABLE reservation (
    id            BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键',
    user_id       BIGINT       NOT NULL COMMENT '预约人ID',
    device_id     BIGINT       NOT NULL COMMENT '设备ID',
    start_time    DATETIME     NOT NULL COMMENT '开始时间',
    end_time      DATETIME     NOT NULL COMMENT '结束时间',
    purpose       VARCHAR(255) NOT NULL COMMENT '使用用途',
    status        TINYINT      NOT NULL DEFAULT 0 COMMENT '0待审核 1已通过 2已驳回 3已取消 4已完成',
    audit_remark  VARCHAR(255) NULL COMMENT '审核备注',
    auditor_id    BIGINT       NULL COMMENT '审核人ID',
    audit_time    DATETIME     NULL COMMENT '审核时间',
    cancel_reason VARCHAR(255) NULL COMMENT '取消原因',
    cancel_time   DATETIME     NULL COMMENT '取消时间',
    create_time   DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    update_time   DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    KEY idx_device_time (device_id, start_time, end_time),
    KEY idx_user_status (user_id, status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='预约表';

-- 7. 使用记录表
CREATE TABLE usage_record (
    id                BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键',
    reservation_id    BIGINT       NOT NULL COMMENT '预约ID',
    device_id         BIGINT       NOT NULL COMMENT '设备ID(冗余)',
    user_id           BIGINT       NOT NULL COMMENT '用户ID(冗余)',
    actual_start_time DATETIME     NULL COMMENT '实际开始时间',
    actual_end_time   DATETIME     NULL COMMENT '实际结束时间',
    use_status        TINYINT      NOT NULL COMMENT '1正常 2提前结束 3失约',
    remark            VARCHAR(255) NULL COMMENT '登记备注',
    registrar_id      BIGINT       NOT NULL COMMENT '登记人ID',
    check_time        DATETIME     NOT NULL COMMENT '登记时间',
    create_time       DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    update_time       DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    UNIQUE KEY uk_reservation (reservation_id),
    KEY idx_device (device_id),
    KEY idx_user (user_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='使用记录表';

-- 8. 报修单表
CREATE TABLE repair_order (
    id            BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键',
    repair_no     VARCHAR(32)  NOT NULL COMMENT '报修单号',
    device_id     BIGINT       NOT NULL COMMENT '设备ID',
    applicant_id  BIGINT       NOT NULL COMMENT '报修人ID',
    fault_type    VARCHAR(50)  NULL COMMENT '故障类型',
    fault_desc    TEXT         NOT NULL COMMENT '故障描述',
    fault_images  VARCHAR(500) NULL COMMENT '图片路径，逗号分隔',
    status        TINYINT      NOT NULL DEFAULT 0 COMMENT '0待处理 1维修中 2已完成 3已驳回',
    handler_id    BIGINT       NULL COMMENT '处理人ID',
    handle_remark VARCHAR(255) NULL COMMENT '处理说明',
    apply_time    DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '报修时间',
    finish_time   DATETIME     NULL COMMENT '完成时间',
    create_time   DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    update_time   DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    UNIQUE KEY uk_repair_no (repair_no),
    KEY idx_device (device_id),
    KEY idx_status (status),
    KEY idx_applicant (applicant_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='报修单表';

-- 9. 报修处理记录表
CREATE TABLE repair_process (
    id              BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键',
    repair_order_id BIGINT       NOT NULL COMMENT '报修单ID',
    action          VARCHAR(30)  NOT NULL COMMENT '提交/受理/转维修中/完成/驳回',
    operator_id     BIGINT       NOT NULL COMMENT '操作人ID',
    remark          VARCHAR(255) NULL COMMENT '备注',
    create_time     DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    KEY idx_repair_order (repair_order_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='报修处理记录表';

-- 10. 操作日志表（加分）
CREATE TABLE operation_log (
    id          BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键',
    user_id     BIGINT       NULL COMMENT '操作人ID',
    username    VARCHAR(32)  NULL COMMENT '操作人账号(冗余)',
    module      VARCHAR(30)  NOT NULL COMMENT '模块',
    action      VARCHAR(50)  NOT NULL COMMENT '动作',
    target_id   VARCHAR(64)  NULL COMMENT '对象ID',
    detail      VARCHAR(500) NULL COMMENT '详情',
    ip          VARCHAR(45)  NULL COMMENT 'IP',
    create_time DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='操作日志表';

-- 11. 公告表（加分）
CREATE TABLE notice (
    id           BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键',
    title        VARCHAR(100) NOT NULL COMMENT '标题',
    content      TEXT         NOT NULL COMMENT '内容',
    publisher_id BIGINT       NOT NULL COMMENT '发布人ID',
    publish_time DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '发布时间',
    status       TINYINT      NOT NULL DEFAULT 1 COMMENT '0下线 1发布',
    create_time  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    update_time  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='公告表';

-- 12. Spark 分析结果表
CREATE TABLE spark_analysis (
    id          BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键',
    metric      VARCHAR(100) NOT NULL COMMENT '指标名',
    result_json TEXT         NOT NULL COMMENT '结果JSON',
    run_time    DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '运行时间',
    PRIMARY KEY (id),
    KEY idx_metric (metric)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='Spark分析结果表';

-- =====================================================================
-- 基础种子数据
-- =====================================================================

INSERT INTO lab (id, name, location, manager_name, description) VALUES
(1, '计算机实验室', '信息楼 A301', '王老师', '基础编程与软件实训'),
(2, '电子实验室', '实验楼 B201', '李老师', '电路与嵌入式实验'),
(3, '物理实验室', '信息楼 A201', '张老师', '基础物理实验'),
(4, '化学实验室', '实验楼 B101', '刘老师', '基础化学实验');

INSERT INTO device_category (id, name, description) VALUES
(1, '计算机类', '台式机、服务器、外设'),
(2, '测量仪器', '示波器、万用表、信号源'),
(3, '光学仪器', '显微镜、光谱仪'),
(4, '机械类', '机床、加工设备'),
(5, '其他', '未分类设备');

INSERT INTO device (id, device_no, name, category_id, lab_id, model, spec, manufacturer, purchase_date, price, location, status, description) VALUES
(1, 'PC-A301-001', '高性能台式机', 1, 1, 'Dell OptiPlex 7090', 'i7-11700/32G/1T SSD', 'Dell', '2023-09-01', 6500.00, 'A301-01工位', 0, '用于程序设计课程'),
(2, 'PC-A301-002', '高性能台式机', 1, 1, 'Dell OptiPlex 7090', 'i7-11700/32G/1T SSD', 'Dell', '2023-09-01', 6500.00, 'A301-02工位', 0, '用于程序设计课程'),
(3, 'OSC-B201-001', '数字示波器', 2, 2, 'Tektronix TBS1104', '100MHz/4通道', 'Tektronix', '2022-03-15', 12000.00, 'B201-示波器柜1', 0, '电子实验测量'),
(4, 'OSC-B201-002', '数字示波器', 2, 2, 'Tektronix TBS1104', '100MHz/4通道', 'Tektronix', '2022-03-15', 12000.00, 'B201-示波器柜2', 1, '通道2损坏，待维修'),
(5, 'SIG-B201-001', '函数信号发生器', 2, 2, 'Rigol DG1022Z', '25MHz/双通道', 'Rigol', '2022-03-20', 3200.00, 'B201-信号源柜1', 0, '电子实验信号源'),
(6, 'MIC-A201-001', '光学显微镜', 3, 3, 'Olympus CX23', '双目/1000倍', 'Olympus', '2021-06-10', 8600.00, 'A201-显微镜柜1', 0, '生物观察实验'),
(7, 'BAL-B101-001', '电子分析天平', 5, 4, 'Sartorius BSA224S', '220g/0.1mg', 'Sartorius', '2021-06-15', 9800.00, 'B101-天平台1', 0, '化学称量实验'),
(8, 'OVEN-B101-001', '电热恒温干燥箱', 5, 4, 'DHG-9070A', '70L/室温+10~250℃', '上海一恒', '2020-11-05', 4600.00, 'B101-干燥区', 2, '已报废，待处置');

