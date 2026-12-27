# 高校实验室设备预约与使用管理系统

基于 Vue + Spring Boot + MySQL 的前后端分离项目，实现设备台账管理、分时段预约（冲突检测）、使用记录登记、设备报修、管理员审批核销，以及学生 / 实验室管理员 / 教师三级权限。

## 技术栈

- 前端：Vue 3 + Vite + Element Plus + Pinia + Vue Router + Axios
- 后端：Spring Boot 2.7 + Spring Security + JWT + MyBatis-Plus
- 数据库：MySQL 8
- 构建：Maven 3.9 + JDK 8（本机环境，Spring Boot 2.7 原生支持）

## 目录结构

```
graduation-design/
├── database/init_db.sql      # 建库建表 + 种子数据
├── backend/                  # Spring Boot 后端
├── frontend/                 # Vue 3 前端
└── docs/                     # 设计文档
```

## 环境要求

- JDK 8+
- Maven 3.6+
- Node.js 18+（本机为 24）
- MySQL 8（本机服务名 MySQL80，root / 123456）

## 启动步骤

### 1. 初始化数据库（仅首次）

```powershell
Get-Content 'D:\graduation-design\database\init_db.sql' -Raw | & 'C:\Program Files\MySQL\MySQL Server 8.0\bin\mysql.exe' -uroot -p123456 --default-character-set=utf8mb4
```

### 2. 启动后端（端口 8080）

```powershell
cd D:\graduation-design\backend
mvn spring-boot:run
```

或打包后运行：

```powershell
mvn -DskipTests package
java -jar target\lab-system-1.0.0.jar
```

首次启动会自动创建三个演示账号。

### 3. 启动前端（端口 5173）

```powershell
cd D:\graduation-design\frontend
npm install   # 仅首次
npm run dev
```

浏览器访问 http://localhost:5173，前端已配置将 /api 代理到 http://localhost:8080。

## 演示账号

| 角色 | 账号 | 密码 |
|---|---|---|
| 实验室管理员 | admin | admin123 |
| 教师 | teacher | 123456 |
| 学生 | student | 123456 |

## 功能清单

- 三级权限：学生 / 实验室管理员 / 教师（JWT 登录鉴权）
- 设备台账：增删改查、状态管理、分类与实验室筛选、统计概览
- 分时段预约：半小时粒度、前后端双重冲突检测、待审核占坑、行锁防并发超订
- 审批核销：管理员通过 / 驳回预约、使用登记（正常 / 提前结束 / 失约）
- 设备报修：提交报修、受理、维修中、完成、驳回，设备状态自动联动
- 数据看板：设备预约量、预约趋势、报修状态分布（ECharts）
- 大数据分析：Hadoop HDFS 数据湖 + Spark 批量分析（设备热度、时段分布、失约率）
- 高并发支撑：Redis 缓存与分布式锁、预约冲突行锁串行化

## 当前进度

核心功能已全部完成并通过接口验证：设备台账、预约与冲突检测、审批核销、使用记录、报修流程、数据看板。

## 云端部署

项目已 Docker 化，整套系统（MySQL / 后端 / 前端 / Hadoop / Spark / Redis）由 `docker-compose.yml` 统一编排：

```bash
docker compose up -d --build
```

大数据分析设计见 `docs/02-大数据方案.md`，Spark 分析脚本见 `spark/analysis.py`。

