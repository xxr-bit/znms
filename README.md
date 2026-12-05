# 智面

面向高校求职者的 AI 模拟面试与求职平台。

- **求职者**：上传简历 → AI 解析 → 匹配岗位 → 模拟面试 → 评估报告 → 投递 → 收邀约
- **招聘方**：发布职位 → 人才库筛选 → 查看简历与授权报告 → 发起邀约
- **平台超管**：账户管理、企业审核、安全审计

## 技术栈

| 层 | 技术 |
|---|---|
| 后端 | Spring Boot 3.2 / JDK 17 / MyBatis-Plus / MySQL 8 |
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

1. 复制环境变量
   ```bash
   cp .env.example .env
   # 填入 DEEPSEEK_API_KEY
   ```

2. 建库
   ```bash
   mysql -u root -p < sql/02_schema.sql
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

## 文档

| 文档 | 用途 |
|---|---|
| `docs/04_业务功能说明书.md` | **业务功能的唯一权威**：66 个功能、22 条规则、9 条状态机 |
| `docs/00_AgentB开发对接说明书.md` | 协作规范与前端实现规范 |
| `docs/contracts/api.md` | 接口的唯一权威（71 个接口） |
| `docs/01_功能设计.md` | 功能与页面补充说明 |
| `docs/02_数据库设计.md` | ER 图与表结构 |
| `docs/03_AI功能设计.md` | 提示词、模型参数、RAG、评测指标（仅后端） |
| `docs/PROGRESS.md` | 双方交接日志 |

> 冲突时：业务功能看 `04`，接口看 `contracts/api.md`，前端行为看 `00`。

## 测试账号

| 角色 | 账号 | 密码 |
|---|---|---|
| 求职者 | 注册即可 | — |
| 招聘方 | 由初始化脚本创建 | 见部署说明 |
| 超管 | `admin` | 首次登录强制修改 |