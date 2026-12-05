# CLAUDE.md · 智面项目约束

## 项目

面向高校求职者的双边求职平台：AI 模拟面试 + 简历诊断 + 招聘闭环。
Web 前后端分离，Spring Boot 3.2 + Vue 3 + MySQL 8。

## 角色分工

| Agent | 目录 | 分支 |
|---|---|---|
| Agent A | `server/` `web-admin/` `sql/` `deploy/` | `feat/backend-ai` |
| Agent B | `web-seeker/` | `feat/seeker-web` |

**不得跨目录修改。** 契约文件 `docs/contracts/` 双方只读。

## 开场必读顺序

1. 本文件
2. `docs/04_业务功能说明书.md`
3. `docs/00_AgentB开发对接说明书.md`
4. `docs/contracts/api.md`
5. `docs/PROGRESS.md` 最后 30 行

## 收尾必做

向 `docs/PROGRESS.md` **追加**一条记录（不得修改他人条目）。

## 硬约束

- 前端语言：**JavaScript**，禁止 TypeScript
- 后端：JDK 17、Spring Boot 3.2、MVC `SseEmitter`（不用 WebFlux）
- 不引入 Spring AI / LangChain4j / Redis / 向量数据库
- 大模型：DeepSeek `deepseek-flash`，Key 只从环境变量读取
- 数据库：MySQL 8，表结构见 `sql/02_schema.sql`
- 枚举值以 `contracts/api.md` §6.8 为准，不得增删
- **禁止把 API Key 写进代码、配置、日志、前端或 git**

## 提交规范

```
<type>(<scope>): <描述>
```
type: feat / fix / style / refactor / docs / chore

## 禁止

- `git push --force` 到 main
- 直接向 main 提交
- 修改契约而不走流程
- 引入白名单外的第三方库（前端白名单见说明书 §9）