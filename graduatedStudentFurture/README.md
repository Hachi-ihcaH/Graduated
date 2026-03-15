# 高校导师学生毕业去向管理系统

根据开发文档 v2.0 实现：Google M3 风格、导师首页展示、学生卡片与详情弹窗、头像 WebP 上传、个人中心与可见性管理。

## 技术栈

- **后端**: Spring Boot 2.7 + Java 8 + Spring Data JPA + H2 文件库 + Spring Security + JWT
- **前端**: Vue 3 + Vite + Element Plus + Vue Router

## 快速开始

### 1. 后端

```bash
cd backend
mvnw.cmd package   # Windows
# 或 mvn package
java -jar target/app.jar
```

默认端口 **8080**。首次运行会在项目根目录生成 `data/student_data.mv.db`。默认管理员：**admin / admin123**（请部署后修改密码）。

### 2. 前端

```bash
cd frontend
npm install
npm run dev
```

浏览器访问 **http://localhost:5173**。开发时 Vite 会将 `/api` 代理到 `http://localhost:8080`。

### 3. 生产部署

- **后端**: 上传 `backend/target/app.jar` 到服务器，执行  
  `nohup java -jar app.jar > log.txt 2>&1 &`
- **前端**: `cd frontend && npm run build`，将 `dist` 部署到 Nginx，并配置 `/api` 反向代理到后端 8080。

## 功能与路由

| 角色   | 说明                     | 路由/入口        |
|--------|--------------------------|------------------|
| 访客   | 首页导师横幅、按年份/去向性质筛选、卡片点击详情弹窗 | `/` 展示大屏     |
| 学生   | 维护去向信息、上传头像(WebP) | `/student` 学生工作台 |
| 导师   | 学生列表、新增学生、编辑档案、可见性、个人中心(头像/简介/密码) | `/admin`、`/profile` |
| 登录   | 统一登录                  | `/login`         |

## 目录结构

```
graduatedStudentFurture/
├── backend/                 # Spring Boot 后端
│   ├── src/main/java/com/graduation/
│   │   ├── entity/          # SysUser(含 avatar/intro), StudentProfile
│   │   ├── repository/      # JPA Repository
│   │   ├── service/         # Auth, Public, Student, Admin
│   │   ├── controller/      # REST API
│   │   ├── security/        # JWT 与当前用户
│   │   └── config/          # Security, JWT, 全局异常
│   └── src/main/resources/application.yml
├── frontend/                # Vue 3 + Vite + Element Plus
│   ├── src/
│   │   ├── views/           # Public, Login, Student, Admin
│   │   ├── api/             # 请求封装与接口
│   │   └── router/
│   └── vite.config.js
├── 开发文档/                 # 开发文档 (v1.0)
├── DATA_FORMAT.md           # 原 xlsx 格式说明（可选）
└── README.md
```

## API 摘要 (v2.0)

| 路径 | 方法 | 权限 | 说明 |
|------|------|------|------|
| `/api/auth/login` | POST | 公开 | 登录获取 Token |
| `/api/public/all` | GET | 公开 | 可见学生简要列表（gradYear, companyType） |
| `/api/public/detail/{id}` | GET | 公开 | 学生详情（寄语、联系方式等） |
| `/api/public/mentor` | GET | 公开 | 导师信息（头像、简介） |
| `/api/user/me` | GET/PUT | 登录 | 当前用户信息 / 更新头像、简介、学生档案 |
| `/api/user/me/password` | PATCH | 登录 | 修改当前用户密码 |
| `/api/student/info` | GET | 学生 | 当前学生档案 |
| `/api/student/update` | PUT | 学生 | 学生更新自己的档案 |
| `/api/admin/all` | GET | 导师 | 全部学生（含未公开） |
| `/api/admin/visible/{id}` | PATCH | 导师 | 切换档案可见性 |
| `/api/admin/students` | POST | 导师 | 新增学生 |
| `/api/admin/students/{userId}/profile` | POST | 导师 | 为学生创建档案 |
| `/api/admin/profiles/{id}` | PUT | 导师 | 编辑档案 |
| `/api/admin/students/{userId}/password` | PATCH | 导师 | 重置密码 |
| `/api/admin/students/{userId}` | DELETE | 导师 | 删除学生 |

请求头需携带：`Authorization: Bearer <token>`（登录接口除外）。

---

根目录下的 `index.html`、`create-sample-data.js`、`DATA_FORMAT.md` 为**原静态 xlsx 方案**，可与本系统并存；本系统数据以 H2 数据库为准。
