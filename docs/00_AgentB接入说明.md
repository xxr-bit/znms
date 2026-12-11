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
你是 Agent B，负责「智面」项目的求职者端前端 web-seeker/。

======================================================================
第一步：同步代码
======================================================================
git fetch
git merge origin/main
git log --oneline -1
# 最新应为 a08eaf1 或更新

git branch --show-current
# 必须是 feat/seeker-web，不是就 git checkout feat/seeker-web

======================================================================
第二步：按顺序读文档
======================================================================
1. CLAUDE.md
2. docs/00_AgentB接入说明.md
3. docs/01_业务功能说明书.md
4. docs/02_开发对接说明书.md   （当前 v1.5）
5. docs/03_接口文档.md         （当前 v2.2）
6. docs/PROGRESS.md 最后 30 行

文档冲突时：业务看 01，接口看 03，前端行为看 02。

======================================================================
第三步：项目背景
======================================================================
智面是面向高校求职者的双边求职平台：
上传简历 → AI 解析 → 匹配职位 → 模拟面试 → 评估报告 → 投递 → 收邀约。
后端、AI、管理端由 Agent A 负责；你只做求职者端前端。

======================================================================
第四步：你的范围
======================================================================
- 只创建和修改 web-seeker/ 目录
- 14 个页面：落地页、登录、注册、工作台、简历中心、简历编辑、
  职位广场、职位详情、匹配分析、面试配置、面试对话、评估报告、
  记录中心、设置
- 不改 server/、web-admin/、sql/、docs/03_接口文档.md

======================================================================
第五步：技术栈（不得替换）
======================================================================
Vue 3 + Vite + JavaScript（禁止 TypeScript）
Element Plus（全量引入）+ @element-plus/icons-vue
Pinia + Vue Router + axios + ECharts + sass + dayjs
开发端口 5173，/api 代理到 http://localhost:8080

======================================================================
第六步：已裁定的口径（不要再问，照做）
======================================================================
1. Element Plus 用【全量引入】：
   import ElementPlus from 'element-plus'
   import 'element-plus/dist/index.css'
   app.use(ElementPlus)
   不要安装 unplugin-auto-import / unplugin-vue-components。

2. 隐私开关只有【两个】：resumePublic、allowContactView。
   报告是否对招聘方可见，不看开关，只看 report_grant 授权。

3. Pinia 只有【三个 store】：user、privacy、notification。

4. 通知类型共【八个】：
   RESUME_PARSE_DONE、REPORT_DONE、
   INVITATION_RECEIVED、INVITATION_ACCEPTED、INVITATION_REJECTED、
   APPLICATION_RECEIVED、APPLICATION_VIEWED、COMPANY_AUDITED。

5. 面试自然结束时，不要轮询 session 拿 reportId：
   收到 done.finished=true → GET /api/interviews/{id} → reportId 必定非 null
   → 直接跳 /app/reports/{reportId}。
   只有报告本身的状态要轮询 GET /api/reports/{id}（2000ms，最长 90 秒）。

6. SSE 必须区分三态：
   0–15 秒          ：显示「面试官正在思考…」，不弹错误
   服务端 15 秒无消息：error 1006 →「未收到面试官回复」+ 重试
   客户端 60 秒无事件：主动 close →「响应超时」+ 重试
   error 1009       ：AI 失败 →「生成失败」+ 重试
   重试只重开流，不重发作答。

7. EventSource 默认会自动重连，必须禁止：
   建立后设置 es.onerror，在 onerror 里立即 es.close()。

8. token 在 SSE 的 query 里：
   不写日志、不埋点、不展示完整 URL、页面卸载必须 close()。

9. 简历列表 GET /api/resumes 返回的是【数组，不分页】。

10. 面试动作只有 FOLLOW_UP / NEXT 两种，没有 SKIP。

11. 错误码按 02 §6.4；
    401 / 1002 / 1011 统一清 token 跳登录；
    错误提示直接展示后端 message，并附 traceId。

======================================================================
第七步：硬性要求
======================================================================
1. 严格按 03 接口文档调用，字段名、枚举值原样使用，不得自创
2. 每个页面必须有加载态、空态、错误态
3. 设计令牌集中放 src/styles/variables.scss，禁止散落硬编码
4. 视觉：克制、留白充足、弱边框、轻阴影，参考 Linear / Vercel
5. 不引入白名单外的第三方库（见 02 §9）
6. 不提交 .env、node_modules、dist
7. 演示数据全部来自后端，不写死假数据

======================================================================
第八步：第一阶段任务（做到这里就停，等验收）
======================================================================
1. 创建 web-seeker 工程（Vite + Vue3 + JS），装依赖
2. 配好路由、Pinia（3 个 store）、axios 请求封装、/api 代理、全局样式变量
3. 实现登录页（POST /api/auth/login）和注册页（POST /api/auth/register）
4. 实现简历中心列表页（GET /api/resumes），含上传入口与解析状态轮询
5. 自测：npm run dev 能起来，浏览器打开 5173 不白屏、控制台无报错
6. 提交：
   git add -A
   git commit -m "feat(seeker): 工程骨架 + 登录注册 + 简历中心"
   git push origin feat/seeker-web
   （首次 push 会要求 GitHub 登录）
7. 在 docs/PROGRESS.md 末尾追加：
   ## 日期 · Agent B
   - 完成：
   - 对接接口：
   - 契约问题：无
   - 阻塞：无
   - 下一步：

======================================================================
第九步：契约有疑问时
======================================================================
写进 docs/PROGRESS.md，标题加 [契约]，不要自己改接口或字段，
也不要自己改 docs/03_接口文档.md。

======================================================================
第十步：做完后回我
======================================================================
1. npm run dev 的访问地址和截图
2. git log --oneline -3
3. PROGRESS.md 里那条记录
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