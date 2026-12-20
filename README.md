# 智面

面向高校求职者的 AI 模拟面试与求职平台。

- **求职者**：上传简历 → AI 解析 → 匹配岗位 → 模拟面试 → 评估报告 → 投递 → 收邀约
- **招聘方**：发布职位 → 人才库筛选 → 查看简历与授权报告 → 发起邀约
- **平台超管**：账户管理、企业审核、安全审计

## 技术栈

| 层 | 技术 |
|---|---|
| 后端 | Spring Boot 3.2 / JDK 21 / MyBatis-Plus / MySQL 8 |
| 求职者端 | Vue 3 / Vite / JavaScript / Element Plus / ECharts |
| 管理端 | Vue 3 / Vite / JavaScript / Element Plus / ECharts |
| 大模型 | DeepSeek `deepseek-flash` |

## 目录

```
docs/            设计与契约文档（先读这里）
sql/             建表脚本
server/          后端服务
web-seeker/      求职者端
web-admin/       管理端
deploy/          部署配置
```

## 快速开始

### 方式一：Docker Compose（推荐，一条命令）

```bash
cp .env.example .env          # 填入 DEEPSEEK_API_KEY
docker compose -f deploy/docker-compose.yml --env-file .env up -d --build
# 求职者端 http://localhost:8088   管理端 http://localhost:8089   后端 http://localhost:8080
```

详见 [deploy/README.md](deploy/README.md)。

### 方式二：本地手动

1. 复制环境变量
   ```bash
   cp .env.example .env
   # 填入 DEEPSEEK_API_KEY
   ```

2. 建库 + 演示数据
   ```bash
   mysql -u root -p < sql/schema.sql
   mysql -u root -p < sql/seed_demo.sql
   ```

3. 启动后端
   ```bash
   cd server && mvn spring-boot:run
   ```

4. 启动求职者端
   ```bash
   cd web-seeker && npm install && npm run dev   # http://localhost:5173
   ```

5. 启动管理端
   ```bash
   cd web-admin && npm install && npm run dev    # http://localhost:5174
   ```

### 演示账号（密码均为 `abc12345`）

`admin`（超管）、`recruiter01`（招聘方/星海科技）、`testuser01`（求职者，本地演示库）

## 文档

| 文档 | 用途 |
|---|---|
| `docs/01_业务功能说明书.md` | **业务功能的唯一权威**：67 个功能、23 条规则、9 条状态机 |
| `docs/02_开发对接说明书.md` | 协作规范与前端实现规范 |
| `docs/03_接口文档.md` | **接口的唯一权威**：72 个接口 |
| `docs/04_数据库设计.md` | ER 图与表结构（33 张表） |
| `docs/05_AI功能设计.md` | 提示词、模型参数、RAG、评测指标（仅后端） |
| `docs/PROGRESS.md` | 双方交接日志 |

> 冲突时：**业务功能看 01，接口看 03，前端行为看 02**。

## 测试账号

| 角色 | 账号 | 密码 |
|---|---|---|
| 求职者 | 注册即可 | — |
| 招聘方 | 由初始化脚本创建 | 见部署说明 |
| 超管 | `admin` | 首次登录强制修改 |