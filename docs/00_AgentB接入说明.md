# Agent B 接入说明（另一台电脑）

> 你负责**求职者端前端** `web-seeker/`。读完这份就能开工。

---

## 0. 你需要什么 / 不需要什么

| 需要 | 不需要 |
|---|---|
| Git | JDK / Maven |
| Node.js 18+（推荐 20 或 22） | MySQL |
| VSCode | DeepSeek API Key |
| Claude Code | 后端任何代码 |

> **不要向任何人索要 `.env` 或 API Key**，前端不需要，也不允许持有。

---

## 1. 先让组长做两件事

1. **把你加成协作者**
   GitHub 仓库 → `Settings` → `Collaborators` → `Add people` → 输入你的 GitHub 用户名 → 你去邮箱点接受。
2. （建议）把仓库改成 **Private**：`Settings` → `General` → 最下方 `Change visibility`。

> 公开仓库只能读，不能推。**不加协作者你无法 push。**

---

## 2. 克隆并切到你的分支

```bash
git clone https://github.com/xxr-bit/znms.git zhimian
cd zhimian
git checkout feat/seeker-web
```

确认分支正确：

```bash
git branch --show-current
# 应输出：feat/seeker-web
```

---

## 3. 首次推送的认证

第一次 `git push` 时会要求登录：

- 弹出浏览器窗口 → 用你的 GitHub 账号登录授权，即可
- 若提示输入用户名密码 → 用户名填 GitHub 用户名，密码填 **Personal Access Token**（不是登录密码）
  - 生成地址：https://github.com/settings/personal-access-tokens/new
  - 权限：`Contents: Read and write`，仓库选 `znms`

---

## 4. 必读文档（按顺序）

| # | 文档 | 读什么 |
|---|---|---|
| 1 | `CLAUDE.md` | 项目硬约束、禁止事项 |
| 2 | `docs/01_业务功能说明书.md` | 67 个功能：前置/主流程/异常/后置 |
| 3 | `docs/02_开发对接说明书.md` | 14 个页面规格、空态文案、轮询、按钮规则 |
| 4 | `docs/03_接口文档.md` | 72 个接口的字段与错误码 |
| 5 | `docs/PROGRESS.md` | 最后 30 行：最近改了什么 |

> 冲突时：**业务看 01，接口看 03，前端行为看 02。**

---

## 5. 开工提示词（直接发给 Claude Code）

```
你是 Agent B，负责求职者端前端 web-seeker/。

开工前按顺序读：
CLAUDE.md、docs/01_业务功能说明书.md、docs/02_开发对接说明书.md、
docs/03_接口文档.md、docs/PROGRESS.md 最后 30 行。

约束：
- 只改 web-seeker/，分支 feat/seeker-web
- Vue3 + Vite + JavaScript（禁止 TypeScript）+ Element Plus + Pinia + ECharts
- 严格按 03 接口文档调用，不得自创字段或枚举
- 不确定的写进 docs/PROGRESS.md 标 [契约]，不要自己改契约

先做：工程骨架 + 登录页 + 简历中心，完成后在 PROGRESS.md 追加一条记录。
```

---

## 6. 工作规则（硬约束）

| 规则 | 说明 |
|---|---|
| 只改 `web-seeker/` | `server/`、`web-admin/`、`sql/`、`docs/03` 一律不动 |
| 分支 | 所有提交在 `feat/seeker-web` |
| 契约只读 | 需要改接口 → 在 `PROGRESS.md` 写 `[契约]` 条目，等 A 回复 |
| 每天先同步 | `git fetch && git merge origin/main` |
| 提交规范 | `feat(seeker): xxx` / `fix(seeker): xxx` |
| 不提交 | `.env`、`node_modules/`、`dist/` |

---

## 7. 目录你会看到什么

```
znms/
├── CLAUDE.md
├── README.md
├── docs/          ← 5 份设计文档
├── sql/           ← 后端用，你别动
├── server/        ← 后端，你别动
├── web-admin/     ← 管理端，你别动
└── web-seeker/    ← 你的，可能还不存在，需要你创建
```

`web-seeker/` 由你新建：

```bash
cd web-seeker
npm create vite@latest . -- --template vue
npm install
npm install element-plus @element-plus/icons-vue pinia vue-router axios echarts sass dayjs
npm run dev
```

开发端口 **5173**，`/api` 代理到 `http://localhost:8080`。

---

## 8. 遇到问题

| 问题 | 怎么办 |
|---|---|
| push 被拒 | 确认已加协作者、分支是 `feat/seeker-web` |
| 拉不到最新 | `git fetch origin` 后 `git merge origin/main` |
| 接口字段对不上 | 写 `PROGRESS.md` 标 `[契约]`，不要自己改 |
| 不确定某页面怎么做 | 先看 `docs/02` §5，仍不清楚再问 |