# web-seeker · 智面求职者端

面向高校求职者的 AI 模拟面试与求职平台——求职者端前端。

## 技术栈

- Vue 3 + Vite + JavaScript（不使用 TypeScript）
- Element Plus（全量引入）+ @element-plus/icons-vue
- Pinia + Vue Router 4 + axios + ECharts 5 + sass + dayjs

## 启动

```bash
npm install
npm run dev
# http://localhost:5173
```

开发环境 `/api` 代理到 `http://localhost:8080`，由 Agent A 的后端提供接口。

## 当前进度（第一阶段）

- [x] Vite + Vue 3 工程骨架
- [x] 路由、路由守卫、三个 Pinia store（user / privacy / notification）
- [x] axios 统一请求封装（token、统一响应体、错误提示、401/1002/1011 跳登录）
- [x] 全局设计令牌与基础样式
- [x] 落地页
- [x] 登录 / 注册
- [x] 工作台（加载态 / 空态 / 错误态）
- [x] 简历中心（上传、解析状态轮询、设默认、删除）
- [x] 简历编辑（五个 Tab、完整度、保存）
- [x] 职位广场 / 职位详情 / 投递弹窗
- [x] 匹配分析（四维评分、命中/差距、改进建议）
- [x] 面试配置（简历/职位或自定义 JD、类型、难度、题数、配额）
- [x] 面试对话（SSE + afterSeq 增量；真实联调通过）
- [x] 评估报告（ECharts 雷达图、报告授权；真实联调通过）
- [x] 记录中心（面试历史 / 投递记录 / 邀约收件箱）
- [x] 设置（个人档案 / 隐私 / 修改密码 / 退出登录）

未完成页面目前为可访问的占位页，后续按 `docs/02_开发对接说明书.md` 与 `docs/03_接口文档.md` 实现。

## 目录

```text
src/
├── api/          # 按接口文档封装的请求模块
├── components/   # 通用组件
├── layouts/      # 登录后布局
├── router/       # 路由与守卫
├── stores/       # user / privacy / notification
├── styles/       # variables.scss + global.scss
├── utils/        # token、格式化、枚举映射
└── views/        # 14 个页面
```

## 硬约束

- 只修改本目录，不改 `server/`、`web-admin/`、`sql/`、`docs/03_接口文档.md`
- 接口字段与枚举值严格按 `docs/03_接口文档.md`，不得自创
- 不提交 `.env`、`node_modules/`、`dist/`
- 不引入依赖白名单外的第三方库