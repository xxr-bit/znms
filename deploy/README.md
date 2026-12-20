# 部署说明

## 方式一：Docker Compose 一键部署（推荐）

前提：已安装 Docker（含 compose 插件）。

在**仓库根目录**执行：

```bash
# 1. 准备环境变量（.env 已在仓库中，若没有则复制 .env.example）
#    至少确认 DEEPSEEK_API_KEY 已填写
cp .env.example .env

# 2. 构建并启动
docker compose -f deploy/docker-compose.yml --env-file .env up -d --build
```

启动后访问：

| 服务 | 地址 |
|---|---|
| 求职者端 | http://localhost:8088 |
| 管理端 | http://localhost:8089 |
| 后端 API | http://localhost:8080 |

首次启动时 MySQL 会自动执行 `sql/schema.sql`（建库建表）和 `sql/seed_demo.sql`（演示数据 + 演示账号）。
数据卷 `mysql-data` 保留数据库，`upload-data` 保留上传的简历文件。

常用命令：

```bash
docker compose -f deploy/docker-compose.yml logs -f server   # 看后端日志
docker compose -f deploy/docker-compose.yml down             # 停止
docker compose -f deploy/docker-compose.yml down -v          # 停止并清空数据（重新初始化）
```

### 说明

- `nginx-seeker.conf` / `nginx-admin.conf` 已配置：
  - 前端 history 路由回退到 `index.html`
  - `/api/` 反向代理到后端
  - **`proxy_buffering off`**：SSE 流式输出必需（否则面试对话会一次性返回）
- 后端通过环境变量读取配置，密钥不进入镜像与代码。
- 需要修改端口时，编辑 `docker-compose.yml` 中 `ports` 映射的左值。

---

## 方式二：本地手动运行（无 Docker）

前提：JDK 21、Maven 3.9+、Node 18+、MySQL 8.0。

```bash
# 1. 建库 + 建表 + 演示数据
mysql -u root -p < sql/schema.sql
mysql -u root -p < sql/seed_demo.sql

# 2. 启动后端（在 server 目录）
mvn -DskipTests package
java -jar target/zhimian-server-0.1.0.jar
# 环境变量：DB_PASSWORD、DEEPSEEK_API_KEY（其余有默认值）

# 3. 启动求职者端（web-seeker 目录）
npm install
npm run dev        # http://localhost:5173，/api 代理到 VITE_API_TARGET（默认 http://172.20.10.11:8080）

# 4. 启动管理端（web-admin 目录）
npm install
npm run dev        # http://localhost:5174
```

如需指向其它后端地址，设置环境变量后再启动前端：

```bash
VITE_API_TARGET=http://127.0.0.1:8080 npm run dev
```

### 生产构建（可选）

```bash
cd web-seeker && npm run build   # 产物在 dist/
cd web-admin  && npm run build   # 产物在 dist/
```

`/api` 的代理只在开发服务器（vite）生效；生产环境需要像 `deploy/nginx-*.conf` 那样用 Nginx 反代 `/api` 到后端。

---

## 演示账号（密码均为 `abc12345`）

| 账号 | 角色 | 说明 |
|---|---|---|
| `testuser01` | 求职者 | 演示数据丰富的求职者（本地库）；全新部署后需自行注册 |
| `admin` | 平台超管 | 可进入管理端超管功能 |
| `recruiter01` | 招聘方 | 绑定企业「星海科技」（已审核） |

> 全新部署时 `seed_demo.sql` 会创建 `admin` 与 `recruiter01`。
> 求职者账号可通过求职者端注册页自行注册。
> **首次部署后请尽快修改演示账号密码。**

---

## 目录

```
deploy/
├── docker-compose.yml     一键部署编排（mysql + server + seeker + admin）
├── backend.Dockerfile     后端多阶段构建
├── web.Dockerfile         前端通用镜像（ARG APP_DIR / NGINX_CONF）
├── nginx-seeker.conf      求职者端 Nginx 配置
├── nginx-admin.conf       管理端 Nginx 配置
└── README.md              本文件
```