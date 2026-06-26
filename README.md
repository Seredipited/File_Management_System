<p align="center">
  <img src="https://img.shields.io/badge/Java-1.8-brightgreen" alt="Java 8">
  <img src="https://img.shields.io/badge/Spring%20Boot-2.7.18-brightgreen" alt="Spring Boot 2.7">
  <img src="https://img.shields.io/badge/Spring%20Cloud-2021.0.9-blue" alt="Spring Cloud 2021">
  <img src="https://img.shields.io/badge/Vue-3.4-4FC08D?logo=vue.js" alt="Vue 3">
  <img src="https://img.shields.io/badge/Vite-5.0-646CFF?logo=vite" alt="Vite 5">
  <img src="https://img.shields.io/badge/MinIO-8.5.7-C72E49?logo=minio" alt="MinIO">
  <img src="https://img.shields.io/badge/license-MIT-blue" alt="License">
</p>

<h1 align="center">📦 StudyCloud</h1>
<p align="center"><strong>基于 Spring Cloud 微服务架构的个人云盘系统</strong></p>
<p align="center">分片上传 · MD5 秒传 · 断点续传 · 在线预览 · 文件分享 · 回收站 · 后台管理</p>

---

## ✨ 功能特性

| 模块 | 功能 |
|------|------|
| 🔐 **用户认证** | 注册/登录、JWT Token 鉴权、第三方登录扩展 |
| 📁 **文件管理** | 文件夹 CRUD、文件重命名/移动、面包屑导航 |
| ⚡ **分片上传** | 大文件自动分片（5MB/片）、实时进度展示 |
| 🔁 **断点续传** | Redis 记录分片状态，中断后仅上传剩余分片 |
| ⚡ **MD5 秒传** | 相同文件无需重复上传，秒级完成 |
| 👁️ **在线预览** | 图片/视频/音频/PDF/文本/Office 多格式预览 |
| 🔗 **文件分享** | 8 位分享码 + 4 位提取码，过期时间控制 |
| 🗑️ **回收站** | 30 天回收站，支持还原和彻底删除 |
| 🛡️ **后台管理** | 用户管理、空间分配、文件管理、系统统计 |
| 🎨 **玻璃拟态** | 暗色主题 + Glassmorphism 设计风格 |

---

## 🏗️ 系统架构

```
┌─────────────────────────────────────────────────────┐
│                    Frontend (Vue 3)                  │
│                   http://localhost:3200               │
└──────────────────────┬──────────────────────────────┘
                       │ HTTP
                       ▼
┌─────────────────────────────────────────────────────┐
│                API Gateway (:8080)                    │
│     Spring Cloud Gateway · JWT Auth · CORS           │
└──┬────────┬──────────┬──────────┬──────────┬────────┘
   │        │          │          │          │
   ▼        ▼          ▼          ▼          ▼
┌──────┐ ┌──────┐ ┌──────┐ ┌──────┐ ┌──────┐
│ Auth │ │ User │ │ File │ │Share │ │Admin │
│:8081 │ │:8082 │ │:8083 │ │:8084 │ │:8085 │
└──┬───┘ └──┬───┘ └──┬───┘ └──┬───┘ └──┬───┘
   │        │         │         │         │
   └────────┴─────────┴─────────┴─────────┘
                      │
       ┌──────────────┼──────────────┐
       ▼              ▼              ▼
  ┌────────┐   ┌──────────┐   ┌────────┐
  │ Nacos  │   │  MySQL   │   │ MinIO  │
  │ :8848  │   │  :3306   │   │ :9000  │
  └────────┘   └──────────┘   └────────┘
                      │
                      ▼
               ┌──────────┐
               │  Redis   │
               │  :6379   │
               └──────────┘
```

---

## 🛠️ 技术栈

| 层级 | 技术 | 版本 |
|------|------|------|
| **语言** | Java | 1.8 |
| **后端框架** | Spring Boot / Spring Cloud | 2.7.18 / 2021.0.9 |
| **微服务治理** | Spring Cloud Alibaba Nacos | 2021.0.6.1 |
| **API 网关** | Spring Cloud Gateway | 2021.0.9 |
| **ORM** | MyBatis-Plus | 3.5.3.1 |
| **对象存储** | MinIO | 8.5.7 |
| **缓存 / 分布式锁** | Redis + Redisson | 3.23.4 |
| **JWT** | jjwt | 0.9.1 |
| **工具库** | Hutool | 5.8.23 |
| **API 文档** | Knife4j | 4.3.0 |
| **数据库** | MySQL | 8.0.33 |
| **前端框架** | Vue 3 + Vite | 3.4 / 5.0 |
| **UI 组件库** | Element Plus | 2.4.4 |
| **HTTP 客户端** | Axios | 1.6.0 |
| **状态管理** | Pinia | 2.1.7 |
| **图表** | ECharts | 5.4.3 |
| **构建工具** | Maven | 3.8+ |

---

## 🚀 快速开始

### 环境要求

- **JDK** ≥ 1.8
- **Maven** ≥ 3.8
- **MySQL** ≥ 8.0
- **Redis** ≥ 6.0
- **MinIO** Server（推荐最新版）
- **Nacos** Server ≥ 2.x
- **Node.js** ≥ 16

### 1. 克隆项目

```bash
git clone https://github.com/Seredipited/StudyCloud.git
cd StudyCloud
```

### 2. 初始化数据库

```bash
# 执行 SQL 初始化脚本
mysql -u root -p < sql/init.sql
```

### 3. 启动基础设施

确保以下服务已启动：

- **Nacos** → `http://localhost:8848`
- **Redis** → `localhost:6379`
- **MinIO** → `http://localhost:9000`（accessKey / secretKey: `minioadmin` / `minioadmin`）

### 4. 启动后端服务

**Windows：**
```bash
start-services.bat
```

**Linux / macOS：**
```bash
chmod +x start-services.sh stop-services.sh
./start-services.sh
```

脚本将自动编译所有模块并按序启动 6 个微服务：
```
auth(8081) → user(8082) → file(8083) → share(8084) → admin(8085) → gateway(8080)
```

**停止服务：**
```bash
# Windows
stop-services.bat

# Linux / macOS
./stop-services.sh
```

### 5. 启动前端

```bash
cd frontend
npm install
npm run dev
```

访问 **http://localhost:3200**

### 6. 测试账号

| 角色 | 用户名 | 密码 | 空间 |
|------|--------|------|------|
| 管理员 | `admin` | `admin123` | 10 GB |
| 普通用户 | `test` | `test123` | 5 GB |

---

## 📁 项目结构

```
StudyCloud/
├── parent/                         # 父工程 — 依赖版本统一管理
├── common/                         # 公共模块
│   └── src/main/java/com/filesystem/common/
│       ├── config/                 # Redis、异常处理等通用配置
│       ├── constant/               # 常量定义（Redis Key）
│       ├── exception/              # 自定义业务异常
│       ├── result/                 # 统一响应体 R / 状态码枚举
│       └── utils/                  # JWT 工具、文件工具类
├── gateway/                        # API 网关（端口 8080）
│   ├── config/                     # CORS 跨域、全局异常处理
│   └── filter/                     # JWT 全局认证过滤器
├── auth-service/                   # 认证服务（端口 8081）
│   ├── controller/                 # 注册 / 登录 / 第三方登录
│   ├── dto/                        # 请求/响应 DTO
│   ├── entity/                     # 用户实体
│   ├── mapper/                     # MyBatis Mapper
│   └── service/                    # 认证业务逻辑
├── user-service/                   # 用户服务（端口 8082）
├── file-service/                   # 文件服务（端口 8083）★ 核心模块
│   ├── config/                     # MinIO 客户端配置
│   ├── controller/                 # 15 个文件操作接口
│   ├── dto/                        # 文件检查 / 分片 / VO
│   ├── entity/                     # 文件实体
│   ├── mapper/                     # 文件 Mapper
│   └── service/                    # 分片上传 / 秒传 / 合并 / 预览
├── share-service/                  # 分享服务（端口 8084）
├── admin-service/                  # 管理服务（端口 8085）
├── frontend/                       # Vue 3 前端
│   └── src/
│       ├── api/                    # Axios 接口封装
│       ├── layouts/                # 主布局组件
│       ├── router/                 # Vue Router 路由配置
│       ├── stores/                 # Pinia 状态管理
│       ├── styles/                 # 全局样式（暗色主题）
│       └── views/                  # 页面组件
├── sql/                            # 数据库初始化脚本
├── start-services.bat / .sh        # 一键启动脚本
├── stop-services.bat / .sh         # 一键停止脚本
└── pom.xml                         # Maven 聚合 POM
```

---

## 🔄 核心流程

### 分片上传 & 秒传

```
用户选择文件
    │
    ▼
前端计算 MD5（SparkMD5）
    │
    ▼
POST /file/check ──→ MD5 已存在？──→ 秒传（复制记录，跳过上传）
    │
    │ MD5 不存在
    ▼
查询 Redis 分片进度（断点续传）
    │
    ▼
循环上传分片（5MB/片，跳过已完成）
    │
    ▼
POST /file/merge ──→ Redisson 分布式锁
    │
    ▼
合并分片 → 上传 MinIO → 保存记录 → 缓存 MD5 → 清理临时文件
```

### API 接口一览

| 模块 | 方法 | 路径 | 说明 |
|------|------|------|------|
| Auth | `POST` | `/auth/register` | 用户注册 |
| Auth | `POST` | `/auth/login` | 用户登录 |
| Auth | `POST` | `/auth/third-party` | 第三方登录 |
| User | `GET` | `/user/info` | 获取用户信息 |
| User | `PUT` | `/user/avatar` | 更新头像 |
| File | `POST` | `/file/check` | MD5 秒传检查 |
| File | `POST` | `/file/upload/chunk` | 分片上传 |
| File | `POST` | `/file/merge` | 合并分片 |
| File | `POST` | `/file/instant-upload` | 秒传 |
| File | `GET` | `/file/list` | 文件列表 |
| File | `POST` | `/file/folder` | 创建文件夹 |
| File | `GET` | `/file/folder-tree` | 文件夹树 |
| File | `PUT` | `/file/rename` | 重命名 |
| File | `PUT` | `/file/move` | 移动文件 |
| File | `DELETE` | `/file/delete` | 删除（移入回收站） |
| File | `GET` | `/file/recycle` | 回收站列表 |
| File | `PUT` | `/file/restore/{id}` | 还原文件 |
| File | `DELETE` | `/file/permanent/{id}` | 彻底删除 |
| File | `GET` | `/file/preview/{id}` | 获取预览 URL |
| File | `GET` | `/file/download/{id}` | 获取下载 URL |
| File | `GET` | `/file/stream/{id}` | 文件流传输 |
| Share | `POST` | `/share/create` | 创建分享 |
| Share | `GET` | `/share/my-list` | 我的分享列表 |
| Share | `DELETE` | `/share/cancel/{id}` | 取消分享 |
| Share | `GET` | `/share/s/{code}` | 通过分享码获取 |
| Share | `POST` | `/share/verify` | 验证提取码 |
| Admin | `GET` | `/admin/users` | 用户列表 |
| Admin | `PUT` | `/admin/users/{id}/space` | 分配空间 |
| Admin | `PUT` | `/admin/users/{id}/status` | 启用/禁用用户 |
| Admin | `DELETE` | `/admin/users/{id}` | 删除用户 |
| Admin | `GET` | `/admin/files` | 文件管理 |
| Admin | `DELETE` | `/admin/files/{id}` | 删除文件 |
| Admin | `GET` | `/admin/stats` | 系统统计 |

---

## 🗄️ 数据库设计

### t_user — 用户表

| 字段 | 类型 | 说明 |
|------|------|------|
| id | BIGINT PK | 用户 ID |
| username | VARCHAR(50) UNIQUE | 用户名 |
| password | VARCHAR(100) | 密码（MD5 加密） |
| nickname | VARCHAR(50) | 昵称 |
| email | VARCHAR(100) | 邮箱 |
| role | VARCHAR(20) | USER / ADMIN |
| status | TINYINT | 0-禁用 / 1-正常 |
| total_space | BIGINT | 总空间（默认 5GB） |
| used_space | BIGINT | 已用空间 |

### t_file — 文件表

| 字段 | 类型 | 说明 |
|------|------|------|
| id | BIGINT PK | 文件 ID |
| file_key | VARCHAR(100) | 文件唯一标识 |
| user_id | BIGINT | 所属用户 |
| parent_id | BIGINT | 父目录 ID |
| file_name | VARCHAR(255) | 文件名 |
| file_type | VARCHAR(20) | folder / file |
| suffix | VARCHAR(20) | 文件后缀 |
| file_size | BIGINT | 文件大小（字节） |
| md5 | VARCHAR(64) | 文件 MD5 |
| category | VARCHAR(20) | text/image/video/audio/office/other |
| storage_path | VARCHAR(500) | MinIO 存储路径 |
| is_deleted | TINYINT | 0-正常 / 1-回收站 / 2-彻底删除 |

### t_share — 分享表

| 字段 | 类型 | 说明 |
|------|------|------|
| id | BIGINT PK | 分享 ID |
| share_code | VARCHAR(20) UNIQUE | 8 位分享码 |
| extract_code | VARCHAR(10) | 4 位提取码 |
| file_id | BIGINT | 文件 ID |
| expire_time | DATETIME | 过期时间 |
| view_count | INT | 浏览次数 |
| download_count | INT | 下载次数 |

---

## 🎯 设计亮点

- **微服务拆分**：按业务边界拆分为 6 个独立服务，职责清晰、可独立部署
- **分布式锁**：Redisson 保障分片合并的并发安全
- **降级处理**：Redis 不可用时上传流程不受影响（仅断点续传降级）
- **统一响应**：`R<T>` 统一封装 code / message / data / timestamp
- **全局异常**：`@RestControllerAdvice` 统一异常处理，防止敏感信息泄露
- **MinIO 自动初始化**：启动时自动检测并创建存储桶
- **用户隔离**：MinIO 路径按 `userId/fileKey.suffix` 组织，天然隔离
- **暗色主题**：CSS 变量 + Glassmorphism 玻璃拟态设计

---

## 📄 License

MIT © 2025 StudyCloud

---

<p align="center">
  <sub>Made with ❤️ by StudyCloud Team</sub>
</p>
