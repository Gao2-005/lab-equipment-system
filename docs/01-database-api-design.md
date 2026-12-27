# 高校实验室设备预约与使用管理系统 — 数据库与接口设计（V1.0）

> 技术栈：Vue 3 + Spring Boot 3 + MySQL 8
> 角色：学生 / 实验室管理员 / 教师
> 预约粒度：半小时；学生预约需管理员审批通过后生效

## 一、调研结论与借鉴点

调研了 GitHub 及公开资料中的同类项目（JG1214/lab-reservation-system、xqh469/lab-equipment-reservation、xzhengdev/LaboratoryManagementSystem、lsyac/lab-management、usnistgov/NEMO 等），可借鉴的成熟做法：

1. 冲突检测双重校验：前端选择时段实时校验 + 后端事务内二次校验。
2. 并发防超订：同一设备同一时段通过数据库行锁（SELECT ... FOR UPDATE）或乐观锁串行化。
3. 待审核预约占坑：待审核与已通过都参与冲突检测，防止审批通过时才发现时段已被占用。
4. 操作审计日志：预约、报修每次状态流转留痕，可追溯。
5. 设备状态联动：报修中 / 报废设备自动禁约，待处理预约自动处理。
6. 失约管理：预约通过但未按时使用，登记失约并统计失约率。
7. 数据看板：设备使用率、预约趋势、热门设备、报修统计。
8. 日历可视化：FullCalendar 色块展示设备占用，点击 / 拖拽选时段。

## 二、亮点建议（按性价比排序）

必做核心亮点：

- 前后端双重冲突检测 + 数据库行锁串行化，杜绝并发双订（论文技术核心）。
- 预约 / 报修双状态机，状态流转图 + 操作日志留痕。
- 设备状态与预约、报修三方联动（维修中自动禁约、报废停用、修复恢复）。

推荐加分项：

- FullCalendar 日历视图：设备当日占用色块可视化，点击快速预约。
- ECharts 数据看板：使用率排行、预约趋势、热门设备、失约率、报修统计。
- 失约管理：管理员批量登记失约，统计失约率，可限制失约学生的预约资格。
- Excel 导入导出：设备台账批量导入，预约 / 使用 / 报修记录导出。
- 站内消息通知：审核结果、报修进度、预约开始提醒。
- 开放时段规则：设备可约时间窗、单次时长上限、提前预约天数限制。
- 幂等防重复提交：前端防抖 + 后端幂等键 / 唯一约束。

可选（不占核心工期）：

- AI 助手：自然语言预约解析、设备推荐，可一键关闭，失败自动降级。

设备与教室预约的关键差异：单台设备是物理互斥资源，同一时段只能被一个人 / 一组人使用，因此冲突检测按「同一设备 + 时间不重叠」即可，不需要教室场景的人数容量控制；若以后要支持同型号多台库存，可在 device 表加 stock 字段扩展。

## 三、数据库设计

统一规范：表名 / 字段小写下划线；主键 id BIGINT 自增；每表 create_time、update_time；InnoDB + utf8mb4。

### 3.1 用户表 sys_user

| 字段 | 类型 | 约束 | 说明 |
|---|---|---|---|
| id | bigint | PK, AI | 主键 |
| username | varchar(32) | unique, not null | 登录账号 |
| password | varchar(64) | not null | BCrypt 加密 |
| real_name | varchar(20) | not null | 真实姓名 |
| user_no | varchar(20) | null | 学号 / 工号 |
| phone | varchar(11) | null | 电话 |
| email | varchar(50) | null | 邮箱 |
| role | tinyint | not null, default 0 | 0 学生，1 实验室管理员，2 教师 |
| status | tinyint | not null, default 1 | 0 禁用，1 正常 |
| create_time / update_time | datetime | not null | 时间戳 |

### 3.2 实验室表 lab

| 字段 | 类型 | 约束 | 说明 |
|---|---|---|---|
| id | bigint | PK, AI | 主键 |
| name | varchar(50) | not null | 实验室名称 |
| location | varchar(100) | not null | 楼栋 / 房间位置 |
| manager_name | varchar(20) | null | 负责人 |
| description | varchar(255) | null | 备注 |
| status | tinyint | not null, default 1 | 0 停用，1 启用 |
| create_time / update_time | datetime | not null | 时间戳 |

### 3.3 设备分类表 device_category

| 字段 | 类型 | 约束 | 说明 |
|---|---|---|---|
| id | bigint | PK, AI | 主键 |
| name | varchar(50) | not null | 分类名 |
| description | varchar(255) | null | 说明 |
| create_time / update_time | datetime | not null | 时间戳 |

### 3.4 设备台账表 device

| 字段 | 类型 | 约束 | 说明 |
|---|---|---|---|
| id | bigint | PK, AI | 主键 |
| device_no | varchar(32) | unique, not null | 设备编号 |
| name | varchar(100) | not null | 设备名称 |
| category_id | bigint | index | 分类 |
| lab_id | bigint | index | 所属实验室 |
| model | varchar(100) | null | 型号 |
| spec | varchar(255) | null | 规格参数 |
| manufacturer | varchar(100) | null | 厂商 |
| purchase_date | date | null | 购置日期 |
| price | decimal(12,2) | null | 单价 |
| location | varchar(100) | null | 存放位置 |
| status | tinyint | not null, default 0 | 0 可用，1 维修中，2 报废 |
| description | varchar(500) | null | 说明 |
| create_time / update_time | datetime | not null | 时间戳 |

索引：uk_device_no(device_no)、idx_category(category_id)、idx_lab(lab_id)、idx_status(status)。

### 3.5 设备开放时段表 device_open_slot（加分，可选）

| 字段 | 类型 | 约束 | 说明 |
|---|---|---|---|
| id | bigint | PK, AI | 主键 |
| device_id | bigint | index, not null | 设备 |
| start_date | date | not null | 开放起始日 |
| end_date | date | not null | 开放结束日 |
| week_days | varchar(20) | not null | 开放星期，如 1,2,3,4,5 |
| open_time | time | not null | 开放开始时间 |
| close_time | time | not null | 开放结束时间 |
| status | tinyint | not null, default 1 | 0 停用，1 启用 |
| remark | varchar(255) | null | 备注 |
| create_time / update_time | datetime | not null | 时间戳 |

索引：idx_device_date(device_id, start_date, end_date)。不配置该表时设备默认全时段可约。

### 3.6 预约表 reservation

| 字段 | 类型 | 约束 | 说明 |
|---|---|---|---|
| id | bigint | PK, AI | 主键 |
| user_id | bigint | index, not null | 预约人 |
| device_id | bigint | index, not null | 设备 |
| start_time | datetime | not null | 开始时间 |
| end_time | datetime | not null | 结束时间 |
| purpose | varchar(255) | not null | 使用用途 |
| status | tinyint | not null, default 0 | 0 待审核，1 已通过，2 已驳回，3 已取消，4 已完成 |
| audit_remark | varchar(255) | null | 审核备注 |
| auditor_id | bigint | null | 审核人 |
| audit_time | datetime | null | 审核时间 |
| cancel_reason | varchar(255) | null | 取消原因 |
| cancel_time | datetime | null | 取消时间 |
| create_time / update_time | datetime | not null | 时间戳 |

索引：idx_device_time(device_id, start_time, end_time) 冲突检测；idx_user_status(user_id, status) 个人列表。

### 3.7 使用记录表 usage_record

| 字段 | 类型 | 约束 | 说明 |
|---|---|---|---|
| id | bigint | PK, AI | 主键 |
| reservation_id | bigint | unique, not null | 一条预约仅一条登记 |
| device_id | bigint | index | 冗余，便于统计 |
| user_id | bigint | index | 冗余 |
| actual_start_time | datetime | null | 实际开始时间 |
| actual_end_time | datetime | null | 实际结束时间 |
| use_status | tinyint | not null | 1 正常，2 提前结束，3 失约 |
| remark | varchar(255) | null | 登记备注 |
| registrar_id | bigint | not null | 登记人（管理员） |
| check_time | datetime | not null | 登记时间 |
| create_time / update_time | datetime | not null | 时间戳 |

### 3.8 报修单表 repair_order

| 字段 | 类型 | 约束 | 说明 |
|---|---|---|---|
| id | bigint | PK, AI | 主键 |
| repair_no | varchar(32) | unique, not null | 报修单号 |
| device_id | bigint | index, not null | 报修设备 |
| applicant_id | bigint | index, not null | 报修人 |
| fault_type | varchar(50) | null | 故障类型 |
| fault_desc | text | not null | 故障描述 |
| fault_images | varchar(500) | null | 图片路径，逗号分隔 |
| status | tinyint | not null, default 0 | 0 待处理，1 维修中，2 已完成，3 已驳回 |
| handler_id | bigint | null | 处理人 |
| handle_remark | varchar(255) | null | 处理说明 |
| apply_time | datetime | not null | 报修时间 |
| finish_time | datetime | null | 完成时间 |
| create_time / update_time | datetime | not null | 时间戳 |

索引：idx_device(device_id)、idx_status(status)、idx_applicant(applicant_id)。

### 3.9 报修处理记录表 repair_process

| 字段 | 类型 | 约束 | 说明 |
|---|---|---|---|
| id | bigint | PK, AI | 主键 |
| repair_order_id | bigint | index, not null | 报修单 |
| action | varchar(30) | not null | 提交 / 受理 / 转维修中 / 完成 / 驳回 |
| operator_id | bigint | not null | 操作人 |
| remark | varchar(255) | null | 备注 |
| create_time | datetime | not null | 时间 |

### 3.10 操作日志表 operation_log（加分）

| 字段 | 类型 | 约束 | 说明 |
|---|---|---|---|
| id | bigint | PK, AI | 主键 |
| user_id | bigint | null | 操作人 |
| username | varchar(32) | null | 冗余 |
| module | varchar(30) | not null | 模块 |
| action | varchar(50) | not null | 动作 |
| target_id | varchar(64) | null | 对象 ID |
| detail | varchar(500) | null | 详情 |
| ip | varchar(45) | null | IP |
| create_time | datetime | not null | 时间 |

### 3.11 公告表 notice（加分，可选）

| 字段 | 类型 | 约束 | 说明 |
|---|---|---|---|
| id | bigint | PK, AI | 主键 |
| title | varchar(100) | not null | 标题 |
| content | text | not null | 内容 |
| publisher_id | bigint | not null | 发布人 |
| publish_time | datetime | not null | 发布时间 |
| status | tinyint | not null, default 1 | 0 下线，1 发布 |
| create_time / update_time | datetime | not null | 时间戳 |

## 四、核心业务规则

1. 冲突检测：同一设备下，新 start_time < 旧 end_time 且新 end_time > 旧 start_time 即冲突；旧记录 status 取 0（待审核）或 1（已通过）。驳回 / 取消 / 已完成不占用时段。
2. 半小时对齐：start_time、end_time 的分钟必须为 00 或 30，且 end_time > start_time。
3. 时长与时效：单次预约不超过 8 小时；不能预约已过去的时段。
4. 状态机（预约）：0 待审核 → 1 已通过 / 2 已驳回；0、1 → 3 已取消；1 → 4 已完成（核销）。
5. 状态机（报修）：0 待处理 → 1 维修中 → 2 已完成；0 → 3 已驳回。
6. 审批通过前必须复查冲突；批量审批时，同批内时段重叠的预约不能一起通过。
7. 核销：仅已通过且时段已到（或已结束）的预约可登记使用；一条预约仅一条登记。
8. 设备联动：维修中 / 报废设备禁止新预约；设备转维修中或报废时，自动驳回待审核预约并通知已通过预约用户。
9. 取消时限：预约开始前 1 小时可自由取消，不足 1 小时需管理员处理。

## 五、后端接口清单（RESTful，统一前缀 /api，统一返回 Result）

### 5.1 认证与个人中心

| 方法 | 路径 | 说明 | 权限 |
|---|---|---|---|
| POST | /auth/login | 登录 | 公开 |
| POST | /auth/register | 注册（学生 / 教师） | 公开 |
| GET | /auth/profile | 当前用户信息 | 登录 |
| PUT | /auth/profile | 修改个人信息 | 登录 |
| PUT | /auth/password | 修改密码 | 登录 |

### 5.2 用户管理

| 方法 | 路径 | 说明 | 权限 |
|---|---|---|---|
| GET | /users | 用户列表 | 管理员 |
| PUT | /users/{id}/status | 启用 / 禁用 | 管理员 |
| PUT | /users/{id}/role | 角色变更 | 管理员 |
| PUT | /users/{id}/password/reset | 重置密码 | 管理员 |

### 5.3 实验室与设备分类

| 方法 | 路径 | 说明 | 权限 |
|---|---|---|---|
| GET / POST / PUT / DELETE | /labs | 实验室增删改查 | 查：登录；改：管理员 |
| GET / POST / PUT / DELETE | /device-categories | 分类增删改查 | 查：登录；改：管理员 |

### 5.4 设备台账

| 方法 | 路径 | 说明 | 权限 |
|---|---|---|---|
| GET | /devices | 设备列表（关键字 / 分类 / 实验室 / 状态筛选） | 登录 |
| GET | /devices/{id} | 设备详情 | 登录 |
| POST | /devices | 新增设备 | 管理员 |
| PUT | /devices/{id} | 编辑设备 | 管理员 |
| DELETE | /devices/{id} | 删除设备 | 管理员 |
| PUT | /devices/{id}/status | 修改设备状态（可用 / 维修中 / 报废） | 管理员 |
| GET | /devices/{id}/occupied | 某日已占用时段（供日历展示） | 登录 |
| POST | /devices/import | Excel 批量导入 | 管理员 |
| GET | /devices/export | Excel 导出 | 管理员 |

### 5.5 开放时段（加分）

| 方法 | 路径 | 说明 | 权限 |
|---|---|---|---|
| GET | /slots/device/{deviceId} | 查询设备可约时段 | 登录 |
| POST / PUT / DELETE | /slots | 时段增删改 | 管理员 |
| POST | /slots/batch | 按周规则批量生成 | 管理员 |

### 5.6 预约

| 方法 | 路径 | 说明 | 权限 |
|---|---|---|---|
| POST | /reservations | 提交预约（冲突检测 + 幂等） | 学生 / 教师 |
| POST | /reservations/check | 冲突预检 | 登录 |
| GET | /reservations/my | 我的预约 | 登录 |
| GET | /reservations/{id} | 预约详情 | 登录 |
| PUT | /reservations/{id}/cancel | 取消预约 | 本人 |
| GET | /reservations/pending | 待审核列表 | 管理员 |
| PUT | /reservations/{id}/approve | 审批通过 | 管理员 |
| PUT | /reservations/{id}/reject | 审批驳回 | 管理员 |
| POST | /reservations/batch-approve | 批量审批 | 管理员 |
| GET | /reservations | 全量预约查询 | 管理员 |

### 5.7 使用记录（核销）

| 方法 | 路径 | 说明 | 权限 |
|---|---|---|---|
| GET | /usages/pending | 待登记列表 | 管理员 |
| POST | /usages | 登记使用（核销） | 管理员 |
| POST | /usages/batch-noshow | 批量登记失约 | 管理员 |
| GET | /usages | 使用记录查询 | 管理员 |
| GET | /usages/export | 导出 | 管理员 |

### 5.8 报修

| 方法 | 路径 | 说明 | 权限 |
|---|---|---|---|
| POST | /repairs | 提交报修 | 学生 / 教师 |
| GET | /repairs/my | 我的报修 | 登录 |
| GET | /repairs/{id} | 报修详情 | 登录 |
| GET | /repairs/{id}/processes | 处理记录 | 登录 |
| GET | /repairs | 全量报修查询 | 管理员 |
| PUT | /repairs/{id}/accept | 受理 | 管理员 |
| PUT | /repairs/{id}/fixing | 转维修中 | 管理员 |
| PUT | /repairs/{id}/finish | 完成维修 | 管理员 |
| PUT | /repairs/{id}/reject | 驳回 | 管理员 |

### 5.9 统计看板与日志

| 方法 | 路径 | 说明 | 权限 |
|---|---|---|---|
| GET | /stats/overview | 首页概览 | 管理员 |
| GET | /stats/device-usage | 设备使用率 | 管理员 |
| GET | /stats/reservation-trend | 预约趋势 | 管理员 |
| GET | /stats/hot-devices | 热门设备 | 管理员 |
| GET | /stats/repair-summary | 报修统计 | 管理员 |
| GET | /logs | 操作日志查询 | 管理员 |

### 5.10 公告与通知（加分）

| 方法 | 路径 | 说明 | 权限 |
|---|---|---|---|
| GET | /notices | 公告列表 | 登录 |
| POST / PUT / DELETE | /notices | 公告管理 | 管理员 |
| GET | /notifications | 我的消息 | 登录 |
| PUT | /notifications/{id}/read | 标记已读 | 登录 |

