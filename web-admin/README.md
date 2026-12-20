# web-admin · 智面管理端

面向招聘方与平台超管的统一管理端。

## 技术栈

- Vue 3 + Vite + JavaScript（不使用 TypeScript）
- Element Plus（全量引入）+ @element-plus/icons-vue
- Pinia + Vue Router 4 + axios + ECharts 5 + sass + dayjs

## 启动

```bash
npm install
npm run dev
# http://localhost:5174
```

开发环境 `/api` 默认代理到 `http://172.20.10.11:8080`，可用环境变量覆盖：

```bash
VITE_API_TARGET=http://127.0.0.1:8081 npm run dev
```

## 构建与部署

```bash
npm install
npm run build
# 产物目录：dist/（已加入 .gitignore，不提交）
```

`vite.config.js` 的 `/api` 代理只在开发服务器生效；生产环境由 Nginx 反代 `/api/` 到后端，配置见 `deploy/nginx-admin.conf`。完整部署方式见 `deploy/README.md`。

## 页面

| 路由 | 页面 | 角色 |
|---|---|---|
| `/admin/login` | 管理端登录 | 公开 |
| `/admin/dashboard` | 主页 | 招聘方 / 超管 |
| `/admin/company` | 企业资料 | 招聘方 |
| `/admin/jobs` | 职位管理 | 招聘方 |
| `/admin/talent` | 人才库 | 招聘方 |
| `/admin/talent/:seekerId` | 候选人详情 | 招聘方 |
| `/admin/invitations` | 邀约管理 | 招聘方 |
| `/admin/users` | 账户管理 | 超管 |
| `/admin/companies` | 企业审核 | 超管 |
| `/admin/audit` | 审计日志 | 超管 |

## 角色与审核

- `RECRUITER`：主页、企业资料、职位管理、人才库、邀约管理。
- `ADMIN`：主页、账户管理、企业审核、审计日志。
- 企业未通过审核时，招聘方只显示「企业资料」，仅允许修改企业名称，并展示审核状态/驳回原因。

## 说明

- 只修改本目录，不改 `server/`、`sql/`、`docs/03_接口文档.md`。
- 设计令牌复用 `web-seeker/src/styles/variables.scss` 的同一套变量。
- 管理端 10 个页面均已按 `docs/03_接口文档.md` §14–18 与后端真实联调。
- 审计日志的 `row-key` 使用 `type-id-createdAt` 复合键（不同类型日志 id 可能重复）。