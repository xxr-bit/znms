# PROGRESS

> 追加式交接日志。两个会话互相看不见，这是唯一共享记忆。
> **只能追加，不得修改他人条目。**
>
> 📌 **2026-12-05 文档重命名**（历史条目中的旧文件名对应关系）：
> `00_AgentB开发对接说明书.md` → `02_开发对接说明书.md`
> `01_功能设计.md` → 已删除（内容并入 01）
> `02_数据库设计.md` → `04_数据库设计.md`
> `03_AI功能设计.md` → `05_AI功能设计.md`
> `04_业务功能说明书.md` → `01_业务功能说明书.md`
> `contracts/api.md` → `03_接口文档.md`
> `sql/02_schema.sql` → `sql/schema.sql`

---

## 2026-12-05 · Agent A（初始化）

- 完成：
  - 业务范围冻结：`00_AgentB开发对接说明书.md`
  - 接口契约冻结：`contracts/api.md` v1.0
  - 数据库设计：`02_数据库设计.md` + `sql/02_schema.sql`（33 张表）
  - 仓库骨架、CLAUDE.md、README、.env.example
- 已确认：
  - 大模型 DeepSeek `deepseek-flash`，Key 已验证
  - 前端 JavaScript，不用 TS
  - 用户负责后端 + AI；队友负责前端界面
- 契约问题：无
- 阻塞：无
- 下一步：
  - Agent A：搭建 `server/` 骨架、实现认证与简历接口
  - Agent B：搭建 `web-seeker/` 骨架、实现登录与简历中心
---

## 2026-12-05 · Agent A（一致性修订）

- 文档对齐：
  - 页面数统一：求职者端 **14**，管理端 **9**，合计 **23**
  - 主文档改名 `docs/00_AgentB开发对接说明书.md`（文件名不再带版本号，版本写在内容里）
  - 新增章节：§3.11 可见性总则、§3.12 排序与计费时机、§4.4 删除语义、
    §5.3 全局导航、§5.4 枚举中文映射与标签色、§5.5 交互与提示规范、
    §5.6 页面跳转关系、§5.7 表单校验规则、§6.9 SSE 补充约定
- 契约 v1.1：
  - 分页示例 size 20→10
  - 删除简历新增 `1006`（存在进行中面试）
  - 删除面试明确副作用（报告隐藏、授权置 REVOKED）
  - SSE 增加响应头/心跳/超时/并发/重连约定
  - 改密后旧 token 失效
- 数据库：`interview_session` 增加 `deleted_at`（软删除）
- 契约问题：无
- 阻塞：无
- 下一步：Agent A 搭建 `server/` 骨架；Agent B 搭建 `web-seeker/` 骨架
---

## 2026-12-05 · Agent A（歧义清扫 v1.2）

- 新增：§3.13 边界情形判定（20 条）、§5.8 空态文案、§5.9 加载/轮询/按钮禁用、§5.10 文案与格式
- 补充：`action` 三值（FOLLOW_UP/NEXT/SKIP）的前端行为；`expRequired`/`educationRequired` 枚举
- 明确：头像不做上传；用户名/邮箱注册后不可改；简历列表不分页；撤回后重投复用原记录
- 契约 v1.2：投递重投、PARSING 删除、grants 返回 []、已删面试报告 1004、职位枚举
- 用户裁定：作品名「智面」、只做技术岗、造 3 份示例简历、面试记录可软删除、有进行中面试的简历禁止删除
- 契约问题：无
- 阻塞：无
- 下一步：Agent A 搭建 `server/` 骨架；Agent B 搭建 `web-seeker/` 骨架
---

## 2026-12-05 · Agent A（开发减负 v1.3）

- 简化（只砍高成本低收益的机制，细节全部保留）：
  - 面试动作 `SKIP` 删除 → 只剩 `FOLLOW_UP` / `NEXT`；结束条件仅「题数用尽 / 用户提前结束」
  - 隐私开关 3 → 2，删除 `allowReportView` 总闸；报告可见只由 `report_grant` 决定
  - `questionStatus` 删除 `SKIPPED`
- 新增 §12 可实现性评估：14 项能力逐项给出实现方式、难度与兜底
- 结论：无「开发不出来」的项；仅 SSE 部署缓冲、PDF 文本提取两处需提前验证，均有兜底
- 契约 v1.3：`done.action` 两值；`/api/privacy` 两字段；grants 去掉总闸错误
- 契约问题：无
- 阻塞：无
- 下一步：Agent A 搭建 `server/` 骨架；Agent B 搭建 `web-seeker/` 骨架
---

## 2026-12-05 · Agent A（AI 设计冻结 v1.0）

- 新增 `docs/03_AI功能设计.md`（仅 Agent A 需要）：
  - AI 网关：统一重试/超时/JSON 校验/上下文预算/日志脱敏
  - 5 个调用点：简历抽取、匹配评分、出题计划、追问判定、报告生成
  - 每个调用点的 system/user prompt、参数、校验规则、兜底方案全部写死
  - 面试官人设：**温和鼓励**
  - RAG：**中文 2-gram + TF-IDF 余弦**（DeepSeek 无 embedding 模型），8 岗约 240 条，内存索引，Hit@3 ≥ 70%
- 明确：分数由后端重算，不采用模型返回的总分
- 契约：无变更
- 阻塞：无
- 下一步：Agent A 搭建 `server/` 骨架；Agent B 搭建 `web-seeker/` 骨架
---

## 2026-12-05 · Agent A（企业级接口文档 v2.0）

- `docs/contracts/api.md` 全量重写：
  - 覆盖 **71 个接口**（求职者端 46 + 管理端 25）
  - 每个接口含：权限、路径/查询/请求体参数表、响应字段表、示例、错误码、幂等说明
  - 新增 §2 公共数据对象（User/Resume/Job/Interview/Report/Grant/Invitation/Notification 等）
  - 新增 §19 枚举总表、§20 错误码总表（含 1014）、§21 状态机总表
  - 补齐管理端：企业、职位、人才库、邀约、超管（账户/审核/审计/配置）
  - 简历列表改为返回数组（与「不分页」一致）
- 同步修订 00 说明书：HTTP 状态码表补 400/405/415；错误码表补 1014/5000
- 契约 v2.0；无破坏性变更（仅新增接口与字段说明）
- 契约问题：无
- 阻塞：无
- 下一步：Agent A 搭建 `server/` 骨架；Agent B 搭建 `web-seeker/` 骨架
---

## 2026-12-05 · Agent A（业务功能说明书 v1.0）

- 新增 `docs/04_业务功能说明书.md`：
  - 66 个功能（FR-AC/RS/JB/AP/MT/IV/RP/IN/NT/DB/AD/AJ/AT/AI/SA）
  - 每个功能含：角色、前置条件、主流程、异常、后置、关联接口、关联页面
  - 22 条业务规则（BR-01~BR-22）
  - 9 条状态机、23 个页面映射、6 条核心业务流程
- 文档权威链明确：
  - 业务功能 → `04_业务功能说明书.md`
  - 接口 → `contracts/api.md`
  - 协作与前端行为 → `00_AgentB开发对接说明书.md`
- 同步修订：00 的读文档顺序、CLAUDE.md 必读顺序、README 文档表
- 契约问题：无
- 阻塞：无
- 下一步：Agent A 搭建 `server/` 骨架；Agent B 搭建 `web-seeker/` 骨架
---

## 2026-12-05 · Agent A（文档整理与对齐）

- 目录重组（旧→新）：
  - `04_业务功能说明书.md` → `01_业务功能说明书.md`
  - `00_AgentB开发对接说明书.md` → `02_开发对接说明书.md`
  - `contracts/api.md` → `03_接口文档.md`
  - `02_数据库设计.md` → `04_数据库设计.md`
  - `03_AI功能设计.md` → `05_AI功能设计.md`
  - `sql/02_schema.sql` → `sql/schema.sql`
- 删除：`01_功能设计.md`（内容并入 01）、`contracts/`（CHANGELOG 并入 03 §22）、`archive/`、旧版 `00_..._v1.0.md`
- 补齐的缺口：
  - 新增 `POST /api/auth/register/recruiter`（FR-AC-08 / BR-23）：招聘方可注册，`PENDING` 状态可登录但仅能看企业资料
  - `1014` 语义统一为「企业未通过审核」，用于管理端受限接口
  - 通知类型 6 → 8，补 `APPLICATION_RECEIVED`、`COMPANY_AUDITED`
  - 管理端新增登录页，页面总数 23 → 24
  - 候选人详情明确「取最近一份已授权报告」
  - 人才库 `sort=match` 无 `jobId` 时退化为 `active`；职位无技能要求时 `matchScore=null`
  - 提前结束时报告题目数按「已作答」校验
  - SSE 无待推送消息时等待 15 秒
  - 平台配置补全 8 个 key，删除无效项 `report.wechat`
  - 学历枚举统一为「专科」（原 大专/专科 混用）
- 版本：01 v1.1 / 02 v1.4 / 03 v2.1 / 04 v0.2 / 05 v1.1
- 契约问题：无
- 阻塞：无
- 下一步：Agent A 搭建 `server/` 骨架；Agent B 搭建 `web-seeker/` 骨架
---

## 2026-12-11 · Agent A（处理 Agent B 的 [契约] 反馈）

- 文档过期表述（02 v1.5 已改）：
  - §4.1 求职者端 13 页 → **14 页**
  - §4.1 管理端 9 页 + 超管 3 页 → **管理端 10 页**（含 `/admin/login`；招聘方 6 + 超管 3）
  - §5.3 `privacy` store「三个开关」→ **两个**（`resumePublic`、`allowContactView`）
  - §6.8 `notificationType`「六个值」→ **八个**
  - §8 Pinia「仅 user/notification」→ **三个 store**（user / privacy / notification）
- Element Plus 引入方式（裁定）：
  - **全量引入** `app.use(ElementPlus)`，**不新增** `unplugin-auto-import` / `unplugin-vue-components`
  - 理由：项目规模小，包体不是瓶颈；避免构建配置与白名单冲突
- 面试自然结束的 `reportId`（03 v2.2 已改）：
  - 规则改为「服务端结束面试时**同步创建**报告记录并写入 `report_id`」
  - 前端拿到 `done.finished=true` 后直接 `GET /api/interviews/{id}`，**该值必定非 null，不需要轮询 session**
- SSE 三态区分（02 v1.5 已补）：
  - 0–15 秒：正常「思考中」，**不弹错误**
  - 服务端 15 秒无消息：`error 1006` →「未收到回复」
  - 客户端 60 秒无事件：主动 close →「响应超时」
  - `error 1009`：AI 失败
  - 重试**只重开流，不重发作答**
- 契约问题：已全部关闭
- 阻塞：无
---

## 2026-12-11 · Agent A（M1 骨架跑通）

- MySQL：`zhimian` 库已建，`sql/schema.sql` **首次实际执行成功**（33 表、8 条配置）
- 服务：`zhimian-server-0.1.0.jar` 启动于 8080，启动耗时 3.0s
- 已验证（curl 实测）：
  - `POST /api/auth/register` → `code=0`，返回 token + user
  - `POST /api/auth/login` → `code=0`
  - `GET /api/auth/me` → 正确返回当前用户
  - 重复注册 → `1010 用户名已存在`
  - 错误密码 → `1012 账号或密码错误`
  - 无 token 访问 → `1002 未登录或登录已失效`
- 修复两处：
  - `LocalDateTime` 序列化为 `2026-12-12T16:22:55+08:00`（新增 JacksonConfig）
  - 注册响应 `createdAt` 由 null 改为数据库默认值
- 未做：求职者档案/隐私行写入、招聘方注册、简历模块
- 契约问题：无
- 阻塞：无
- 下一步：简历上传 + 解析（PDFBox/POI → DeepSeek 抽取）

---

## 2026-12-11 · Agent B（第一阶段）

- 完成：
  - Vite + Vue 3 + JavaScript 工程骨架，Element Plus 全量引入，`/api` 代理 8080
  - 路由与守卫、三个 Pinia store（user / privacy / notification）
  - axios 统一封装：token、统一响应体、错误 message + traceId、401/1002/1011 清 token 跳登录
  - 设计令牌 `src/styles/variables.scss` + 全局样式
  - 页面：落地页、登录、注册、工作台、简历中心（上传 + 解析轮询 + 设默认 + 删除）、简历编辑（五个 Tab）
  - 其余 8 个页面已建可访问占位路由，待后续实现
  - `npm run dev`、`npm run build` 通过；1440×900 浏览器实测无白屏、控制台无报错
- 对接接口：
  - `POST /api/auth/register`、`POST /api/auth/login`、`GET /api/auth/me`
  - `GET /api/resumes`、`POST /api/resumes/upload`、`GET /api/resumes/{id}`、`PUT /api/resumes/{id}`、`DELETE /api/resumes/{id}`
  - `PUT /api/resumes/{id}/default`、`GET /api/resumes/{id}/status`、`POST /api/resumes/{id}/retry-parse`
  - `GET /api/dashboard`、`GET /api/notifications`、`GET /api/notifications/unread-count`、`PUT /api/notifications/{id}/read`、`PUT /api/notifications/read-all`
- 契约问题：无
  - 备注：`echarts@5` 有 1 个 moderate XSS 安全公告；按 02 §8 固定 ECharts 5，报告页雷达图不使用 HTML tooltip。`vue-router` 已按 02 §8 固定 4.x。
- 阻塞：无
  - 本机未启动 MySQL / 8080 后端，联调使用临时 mock（未提交）；正式联调需 A 的 8080 服务或可访问地址。
- 下一步：职位广场 + 职位详情 + 投递，然后匹配分析。

---

## 2026-12-11 · Agent B（第二阶段 · B 方案）

- 方案：本机 `localhost:8080` 不可达（curl exit 7），按 B 方案继续做页面
- 完成：
  - 职位广场：keyword / city / expRequired 筛选、page/size 分页、职位卡片（企业/城市/薪资/经验/学历/发布时间/技能）、已投递状态、加载/空/错误态
  - 职位详情：企业信息、JD 全文、技能标签、招聘人数、投递按钮、用此 JD 模拟面试；已投递时按钮禁用
  - 投递弹窗：选择已解析简历 → `POST /api/applications`；处理 `1010`（已投递）与 `1006`（简历未解析成功）；成功后刷新为「已投递」
  - 匹配分析：选择简历、从在招职位带入 JD（标注来源）、手动粘贴 JD；`POST /api/match`；展示总分/等级、四维进度条、命中/差距两列、改进建议；分析中显示 3–15 秒 loading
  - 本机临时 mock 验证页面结构与交互（mock 未提交，不在 git 中）
- 对接接口：
  - `GET /api/jobs`
  - `GET /api/jobs/{id}`
  - `GET /api/resumes`
  - `POST /api/applications`
  - `POST /api/match`
- 契约问题：无
- 阻塞：无
  - 8080 不可达，未做真联调；A 的后端可访问后需再走一遍上传 → 投递 → 匹配。
- 下一步：面试配置 + 面试对话（SSE）

---

## 2026-12-11 · Agent A（简历模块后端完成）

- 新增 `resume` 模块：
  - 上传：PDF/DOCX 校验（扩展名 + 文件头魔数 + 10MB + 10 份上限）、扣解析配额、异步解析
  - 解析：PDFBox / POI 抽文本 → DeepSeek JSON 抽取 → 五板块落库 → 完整度评分
  - 接口：列表 / 上传 / 详情 / 更新 / 删除 / 设默认 / 状态轮询 / 重试解析
- 实测结果：
  - 上传 docx → PENDING → SUCCESS（约 3 秒），完整度 100
  - 抽取正确：姓名/手机/邮箱/城市/学历、教育 1 条、实习 1 条、项目 1 条、技能 6 条
  - 更新：改名 + 替换结构后完整度重算为 25（联系方式 10 + 技能 15）
  - 设默认、删除、越权（1004）均符合
  - 错误分支：txt → 1007；伪装 docx → 1007；对成功简历重试 → 1006
  - 配额：仅有效上传计次（used=2），非法文件不扣
- 修复：异步解析改为「事务提交后投递线程池」，解决异步线程读不到未提交记录的竞态
- 契约问题：无
- 阻塞：无
- 下一步：职位 + 投递 + 匹配接口

---

## 2026-12-11 · Agent B（第三阶段 · B 方案）

- 方案：本机 8080 不可达（`/api/jobs`、`/api/jobs/1`、`/api/match` 均 `000`），只做面试配置页，未实现面试对话与报告页
- 完成：
  - `/app/interviews/new`：简历选择（只列 `SUCCESS`，默认选 `isDefault`）、职位选择或自定义 JD、URL `?jobId=3` 自动选中并带出 JD
  - 面试类型 TECH / HR / MIXED、难度 JUNIOR / MID / SENIOR、题数 5 / 8 / 10
  - 今日剩余次数展示；无可用简历、配额为 0、未选职位且未填 JD 时禁用并显示原因
  - 提交 `POST /api/interviews` → 拿 `id` → 跳 `/app/interviews/{id}`（当前为占位页，按约定未实现对话）
  - 处理 `1005` / `1006` / `1009`；加载态 / 空态 / 错误态齐全
  - 本机临时 mock 验证（mock 未提交，不在 git 中）
- 对接接口：
  - `GET /api/resumes`
  - `GET /api/jobs`
  - `GET /api/jobs/{id}`
  - `GET /api/dashboard`
  - `POST /api/interviews`
- 契约问题：无
- 阻塞：无
  - 8080 不可达，未做真联调；等 A 的后端可访问后补一次真实创建面试验证。
- 下一步：等 SSE / 报告接口就绪后实现面试对话与评估报告

---

## 2026-12-11 · Agent B（第四阶段 · A 方案真联调）

- 后端：`http://172.20.10.11:8080`，`testuser01 / abc12345` 登录 `code=0`
- 完成真联调：
  - 职位广场：`keyword=Java`、`city=青岛`、`expRequired=应届` 结果均正确；`size=2` 分页 page1=[4,3]、page2=[2,1]，total=4
  - 职位详情：JD 全文、技能标签、招聘人数正常；job 1/4 已投递，job 2/3 未投递
  - 投递：job2 + resume2 成功 → 已投递；重复投递同职位 → `1010`；上传新 docx 后立即投递 → `1006`；记录中心撤回 job2 → `WITHDRAWN`；再次投递成功
  - 匹配分析：job1 带入 JD → 35 分「低匹配」；纯手贴 JD → 25 分「低匹配」；四维分/命中/差距/建议正常
  - 记录中心：投递记录 Tab 真数据可用，撤回成功；面试历史/邀约 Tab 因后端 5000 显示错误态
- 新增：
  - `RecordsView` 三 Tab（面试历史 / 投递记录 / 邀约收件箱），含撤回投递、再次投递闭环
  - `JobDetail` 去掉按钮区重复的投递状态标签
  - `GET /api/notifications/unread-count` 后台轮询改为静默失败，避免后端 500 反复刷 Toast
- 对接接口：
  - `GET /api/jobs`、`GET /api/jobs/{id}`
  - `GET /api/resumes`、`POST /api/resumes/upload`（1006 测试）
  - `POST /api/applications`、`GET /api/applications`、`PUT /api/applications/{id}/withdraw`
  - `POST /api/match`
  - `GET /api/interviews`、`GET /api/invitations`（当前 5000）
  - `GET /api/dashboard`、`GET /api/notifications*`（当前 5000）
- 契约问题：无；字段名、枚举、错误码 `1010/1006` 与 03 一致
- 阻塞：无（职位 → 投递 → 匹配链路已跑通）
- 下一步：A 修复下列 500 后补测通知 / 记录中心三 Tab / 面试配置；再等 SSE / 报告接口

---

## 2026-12-11 · Agent B（[契约] 后端 500 待 A 排查）

- 现象：以下接口在 `172.20.10.11:8080` 均返回 `code=5000 服务端异常`：
  - `GET /api/dashboard`
  - `GET /api/notifications/unread-count`
  - `GET /api/notifications?page=1&size=10`
  - `GET /api/interviews?page=1&size=10`
  - `GET /api/invitations?page=1&size=10`
- 影响页面：
  - 工作台（dashboard）
  - 顶栏通知铃铛（unread-count）
  - 记录中心「面试历史」「邀约收件箱」Tab
  - 面试配置页（依赖 dashboard 的今日剩余次数）
- 说明：职位、投递、匹配、简历接口均正常；以上 5 个接口需要 A 查后端异常栈（traceId 已在前端提示中展示）。
- 阻塞：无（不影响本轮 A 方案主链路验收）
- 下一步：等 A 修复后补测

---

## 2026-12-11 · Agent A（职位 + 投递 + 匹配后端完成）

- 新增 `job` / `match` 模块：
  - `GET /api/jobs`：分页 + keyword（标题或技能）/city/expRequired 筛选，只返回 ONLINE，带 applied 与 applicationStatus
  - `GET /api/jobs/{id}`：详情（JD、人数、技能、已投递状态），浏览数 +1
  - `POST /api/applications`：校验职位在线 + 简历归属且 SUCCESS + 重复投递 1010；撤回后重投复用原记录；写入规则匹配分；通知招聘方
  - `GET /api/applications`：分页 + 状态筛选
  - `PUT /api/applications/{id}/withdraw`：仅 SUBMITTED/VIEWED 可撤回
  - `POST /api/match`：AI 四维评分（技能 40/经验 25/学历 15/项目 20），后端重算总分
  - `GET /api/match/{id}`
- 规则匹配（管理端/投递用）：技能 70 + 经验 15 + 学历 15
- 新增 `sql/seed_demo.sql`：2 家企业 + 4 个职位 + 13 条技能要求（幂等）
- 实测结果：
  - 职位列表 total=4，keyword=Java 命中 1 条
  - 投递成功 matchScore=42；重复投递 1010；撤回后重投复用 id=1
  - 职位列表 applied 标记正确
  - AI 匹配：四维分 + 命中/差距/建议正常，createdAt 已回填
- 修复：`match_result` 插入后未回查导致 createdAt 为 null
- 契约问题：无
- 阻塞：无
- 下一步：面试模块（创建场次/出题/SSE/报告）
---

## 2026-12-11 · Agent B（第五阶段 · A 方案：设置 / 通知 / 工作台）

- 后端状态：此前 [契约] 里的 `dashboard`、`notifications`、`profile`、`privacy`、`interviews`、`invitations` 已全部上线（带 token `code=0`），本条关闭此前 500 问题
- 完成真联调：
  - 设置：个人档案 GET/PUT 真数据；城市改「青岛」保存成功，已改回「济南」
  - 隐私：GET + 开关立即 PUT；`resumePublic` 关→开、`allowContactView` 开→关均成功，最终恢复 `resumePublic=true`、`allowContactView=false`
  - 修改密码：表单校验 + `PUT /api/account/password` 已接线；接口当前仍 `5000`，成功后的清 token 跳登录逻辑已实现，待 A 上线后补测
  - 通知面板：unread-count 60 秒轮询（失败静默）、最近 10 条真数据、单条已读 / 全部已读、按 `bizType` 跳转
  - 工作台：真实 quota 0/2 面试、3/5 解析、0 邀约、0 未读通知；新增「未读通知」卡片；最近面试空态
  - 记录中心：面试历史 / 邀约收件箱空态真实渲染；投递记录保持可用
- 新增 / 调整：
  - `SettingsView` 接入 `GET/PUT /api/profile`、`GET/PUT /api/privacy`、`PUT /api/account/password`
  - `DashboardView` 增加「未读通知」统计卡
  - `AppLayout` 通知面板增加加载失败错误态与重试
  - `request.js` 支持 `silent` 配置，unread-count 轮询失败不再刷 Toast
- 对接接口：
  - `GET/PUT /api/profile`
  - `GET/PUT /api/privacy`
  - `PUT /api/account/password`（当前 5000）
  - `GET /api/notifications/unread-count`、`GET /api/notifications`、`PUT /api/notifications/{id}/read`、`PUT /api/notifications/read-all`
  - `GET /api/dashboard`
  - `GET /api/interviews`、`GET /api/invitations`
- [契约] / 阻塞：`PUT /api/account/password` 仍返回 `5000`（未实现），修改密码成功路径无法联调；前端已按 03 接线，接口上线后即可验证
- 下一步：A 上线改密接口后补测「改密 → 清 token → 新密码登录」；再等 SSE / 报告接口

---

## 2026-12-11 · Agent A（补齐 9 个轻量接口）

- 新增：
  - `GET/PUT /api/profile`：档案读取/更新（不存在则自动创建）
  - `GET/PUT /api/privacy`：两个开关，默认 false
  - `GET /api/dashboard`：hasResume、defaultResumeId、今日配额、最近 3 场面试、未读邀约/通知
  - `GET /api/notifications`、`/unread-count`、`PUT /{id}/read`、`PUT /read-all`
  - `GET /api/interviews`：面试历史分页（当前空列表，结构已就绪）
  - `GET /api/invitations`：邀约分页（当前空列表）
- 实测：profile 读写、privacy 读写、dashboard 聚合、通知 3 条列表、单条已读、全部已读、面试空分页、邀约空分页 全部正常
- 修复：查询误用 `interview_session.report_id`（该列不存在），改为 `LEFT JOIN interview_report` 取 `r.id`
- 契约问题：无（03 文档已同步说明报告通过 `session_id` 关联）
- 阻塞：无
- 下一步：面试模块（创建场次 / 出题 / SSE / 报告）
---

## 2026-12-11 · Agent A（补 PUT /api/account/password）

- 新增 `PUT /api/account/password`：校验原密码 → 新密码规则 → 禁止与原密码相同 → 更新密码并 `token_version + 1`
- 实测：原密码错 1001；正常改密 code=0；旧 token 立即 1002；新密码可登录
- 契约问题：无（此前 5000 已关闭）
- 阻塞：无
- 下一步：面试模块（创建场次 / 出题 / SSE / 报告）
---

## 2026-12-11 · Agent B（第六阶段 · B 方案：面试对话 + 评估报告）

- 方案：`POST /api/interviews`、`/interviews/{id}/messages`、`/reports/{id}`、`/companies/visible` 仍为 `5000`，按 B 方案完成前端 + 本地临时 mock 验证（mock 未提交）
- 改密补测：`testuser01` `abc12345` → `abc12345x`（`code=0`）→ 旧 token `1002` → 新密码登录成功 → 改回 `abc12345`，全部通过
- 面试对话 `/app/interviews/:id`：
  - 历史消息恢复；最后一条是面试官时不空开流，最后一条是 CANDIDATE / 无消息时才开流，避免无意义 1006
  - SSE：token 放 query、禁止自动重连、页面卸载 close；0–15 秒「思考中」、15 秒 1006「未收到回复」、60 秒「响应超时」、1009「生成失败」；重试只重开流
  - `FOLLOW_UP` 题号不变；`NEXT` 题号 +1；`finished=true` → `GET /api/interviews/{id}` → `reportId` → 报告
  - 作答 1–2000 字、Enter 发送 / Shift+Enter 换行；发送后禁用输入直到下一条消息完成
  - 提前结束二次确认 → `POST /finish` → `reportId`
  - 本地 mock 验证：FOLLOW_UP / NEXT / finished / 提前结束 全部通过
- 评估报告 `/app/reports/:id`：
  - `GENERATING` 2 秒轮询、最长 90 秒；`FAILED` 重试；`SUCCESS` 展示总分/等级/五维雷达/逐题点评/改进清单/推荐方向
  - ECharts 5 雷达图，tooltip 关闭（不使用 HTML 拼接）；`@media print` 隐藏导航和按钮
  - 授权弹窗：`GET /api/companies/visible`、多选 `POST /grants`、`DELETE /grants/{companyId}`；`grants` 空数组
  - 本地 mock 验证：SUCCESS / GENERATING / FAILED / retry / grant / revoke 全部通过
- QA：14 条路由在 1440×900 下无白屏、无 `console.error` / exception；1280×900 下无横向滚动；列表页加载/空/错误三态已覆盖
  - 备注：ECharts 5.6 在 dev 下有一条 radar tick warning（非 error），不影响功能
- 对接接口（当前 5000，待 A 上线）：
  - `POST /api/interviews`
  - `GET /api/interviews/{id}`、`GET /api/interviews/{id}/messages`
  - `GET /api/interviews/{id}/stream?token=`
  - `POST /api/interviews/{id}/answers`、`POST /api/interviews/{id}/finish`
  - `GET /api/reports/{id}`、`POST /api/reports/{id}/retry`
  - `GET /api/companies/visible`
  - `POST /api/reports/{id}/grants`、`DELETE /api/reports/{id}/grants/{companyId}`
- [契约] / 阻塞：面试与报告接口仍返回 `5000`，真实联调待 A 上线；mock 仅本地
- 下一步：A 上线面试/报告接口后真联调，重点验证 SSE 部署缓冲、`finished` 后的 `reportId`、报告授权与撤销

---

## 2026-12-11 · Agent A（面试 + 报告模块完成）

- 新增面试模块：
  - `POST /api/interviews`：校验简历/职位/JD/题数、扣面试配额、AI 生成题目计划、落库题目与第 1 题消息（实测约 4.3 秒）
  - `GET /api/interviews/{id}`、`GET /{id}/messages`
  - `POST /{id}/answers`：落库作答 → AI 追问判定（后端二次判定覆盖）→ 追问或下一题；题数用尽自动结束
  - `GET /{id}/stream`（SSE）：支持 `afterSeq` 增量拉取、15 秒等待、`token/done/error` 事件
  - `POST /{id}/finish`：结束并同步创建报告记录
  - `DELETE /{id}`：软删除并撤销所有授权
- 新增报告模块：
  - 异步生成五维评分 + 逐题点评，状态 `GENERATING → SUCCESS / FAILED`
  - `GET /api/reports/{id}`、`POST /{id}/retry`
  - 授权：`GET /api/companies/visible`、`GET/POST /api/reports/{id}/grants`、`DELETE /{id}/grants/{companyId}`
- 实测：
  - 创建面试 4.3s；首题正确；短回答触发追问 1016ms；长回答进入下一题
  - SSE 逐字推送 + done 事件（action/currentSeq/finished）正确
  - 提前结束返回 reportId；报告约 6 秒生成 SUCCESS，五维分与逐题点评正常
  - 授权 → 报告 grants 显示 ACTIVE → 撤销变 REVOKED；对成功报告重试 1006
- 修复两处：
  - 报告逐题点评题号错位：改为按题分组、显式标注【第N题】并只评估已作答题
  - 异步报告任务在事务提交前启动读不到状态：改为 afterCommit 后投递
- 契约：03 v2.3 增加 SSE `afterSeq`；02 v1.6 同步说明
- 阻塞：无
- 下一步：管理端（企业/职位/人才库/邀约/超管）
---

## 2026-12-11 · Agent B（第七阶段 · A 方案：面试与报告真联调）

- 同步：`4a1f980`，已读 03 v2.3 / 02 v1.6 的 `afterSeq` 说明
- 修改：
  - `buildStreamUrl` 增加 `afterSeq`（默认 0）
  - 面试对话维护 `lastSeq`，`done` 后刷新历史获取真实 `seqNo`；刷新/重连只拉增量，不重复渲染
- 真联调：
  - 面试配置页创建面试（约 4 秒）→ `/app/interviews/2`，第 1 题在历史中
  - 短回答「我负责订单模块的接口开发。」→ `FOLLOW_UP`，题号 1 不变
  - 长回答 → `NEXT`，题号 2；SSE URL 实测 `afterSeq=3`
  - 刷新页面 → 历史完整恢复，最后一题未重复渲染
  - 提前结束 → `reportId=2` → 报告 `SUCCESS`（64 分 / 合格，雷达、逐题、改进、推荐正常）
  - 报告逐题点评 1 题，题号 1 与第 1 题文字一致（只评估已作答题）
  - 授权「星海科技」→ `ACTIVE`；撤销 → `REVOKED`
  - 记录中心：2 场面试；查看报告正常；删除面试 2 后 `GET /reports/2` 返回 `1004`
  - 边界：第三次创建 → `1005`；SSE `afterSeq=9999` → 15 秒后 `1006`；改密后旧 token → `1002`；账号密码已恢复 `abc12345`
  - 未走到：自然 `finished=true`（只答 2 题后提前结束，mock 已验证）；`GENERATING` / `FAILED` 真实状态（报告约 6 秒内 SUCCESS，mock 已验证）
- 对接接口：
  - `POST /api/interviews`、`GET /api/interviews/{id}`、`GET /api/interviews/{id}/messages`
  - `GET /api/interviews/{id}/stream?token=&afterSeq=`
  - `POST /api/interviews/{id}/answers`、`POST /api/interviews/{id}/finish`
  - `GET /api/reports/{id}`、`POST /api/reports/{id}/retry`
  - `GET /api/companies/visible`、`GET/POST /api/reports/{id}/grants`、`DELETE /api/reports/{id}/grants/{companyId}`
  - `GET /api/interviews`、`DELETE /api/interviews/{id}`
- 契约问题：无；`afterSeq` 行为与 03 v2.3 一致
- 阻塞：无
  - 备注：联调中偶发 502/超时（非面试主链路），重试后正常
- 下一步：最终 QA / 管理端联调

---

## 2026-12-11 · Agent B（第八阶段 · 管理端 B 方案）

- 同步：`461c41a`，CLAUDE.md 已更新归属：Agent B 负责 `web-seeker/` + `web-admin/`
- 探测：`/api/admin/dashboard`、`/api/admin/company`、`/api/admin/jobs`、`/api/admin/talent` 均 `5000`；`POST /api/auth/register/recruiter` 也 `5000`，按 B 方案先做 UI + 本地 mock
- 新增 `web-admin/`：
  - Vue 3 + Vite + JavaScript + Element Plus 全量引入 + Pinia + Vue Router 4 + ECharts 5 + axios + sass + dayjs
  - 端口 5174，`/api` 默认代理 `172.20.10.11:8080`，支持 `VITE_API_TARGET` 覆盖
  - 设计令牌复用 `web-seeker/src/styles/variables.scss`
- 10 个页面：
  - `/admin/login`：招聘方/超管登录，SEEKER 拒绝；PENDING 招聘方跳企业资料
  - `/admin/dashboard`：5 项汇总 + 角色快捷入口
  - `/admin/company`：企业资料 GET/PUT；审核中/驳回仅允许改名称；驳回原因展示
  - `/admin/jobs`：列表/状态筛选/分页；新建/编辑/上下架/删除；技能标签 ≤15；职位投递抽屉
  - `/admin/talent`：目标岗位/年限/学历/技能/匹配区间/关键词/只看已投递；排序；规则匹配说明
  - `/admin/talent/:seekerId`：基本信息、联系方式打码、简历五板块只读、规则匹配（标注非 AI）、报告摘要雷达、发起邀约
  - `/admin/invitations`：状态/职位筛选、有效期、撤销 PENDING
  - `/admin/users`：角色/状态/关键词筛选；封禁/解封、角色调整（转招聘方选企业）、临时密码仅显示一次
  - `/admin/companies`：审核状态筛选；通过/驳回（驳回必填原因）
  - `/admin/audit`：类型/操作人/时间区间筛选；展开详情 JSON
  - 角色菜单：招聘方 5 项、超管 4 项；企业未审核时仅显示企业资料并提示
- 本地 mock 验证：招聘方/超管登录、主页、人才库、候选人详情、审计日志、职位/企业/邀约/用户/企业审核页面均正常；企业 PENDING 限制状态正常
- 对接接口（当前 5000，待 A 上线）：
  - `GET /api/admin/dashboard`、`GET/PUT /api/admin/company`
  - `GET/POST /api/admin/jobs`、`GET/PUT/DELETE /api/admin/jobs/{id}`、`PUT /{id}/status`、`GET /{id}/applications`
  - `GET /api/admin/talent`、`GET /api/admin/talent/{seekerId}`
  - `GET/POST /api/admin/invitations`、`PUT /{id}/cancel`
  - `GET /api/admin/users`、`PUT /{id}/status`、`PUT /{id}/role`、`POST /{id}/reset-password`
  - `GET /api/admin/companies`、`PUT /{id}/audit`
  - `GET /api/admin/audit/logs`
- [契约] / 阻塞：
  - 管理端 25 个接口当前均未上线（`5000`）
  - 招聘方注册接口 `5000`，无法创建真实招聘方账号；企业审核也没有超管账号可用
  - 需要 A 上线管理端接口，并提供已审核的招聘方测试账号、超管账号（或初始化脚本）
- 顺手补测未完成：
  - 自然结束：`testuser01` 今日面试配额已 `2/2`，无额外配额跑完整 5 题
  - 报告 `GENERATING` / `FAILED`：真实报告约 6 秒内 `SUCCESS`，且无失败报告可造
- 下一步：A 上线管理端接口并给测试账号后真联调；配额重置后补测自然结束与报告状态

---

## 2026-12-11 · Agent A（管理端第一批：企业/职位/人才库/邀约）

- 新增管理端（权限：RECRUITER，未审核企业返回 1014）：
  - `GET/PUT /api/admin/company`：企业资料；审核通过前只允许改名称
  - `GET /api/admin/dashboard`：候选人数、在招职位、投递数、邀约数、已接受邀约
  - 职位：列表/创建/详情/更新/上下架/删除/该职位投递（7 个）
  - 人才库：列表（岗位/年限/学历/技能/匹配度/关键词/只看已投递，支持 jobId 算规则分、三种排序）
  - 候选人详情：简历五板块、规则匹配、报告摘要（仅 ACTIVE 授权）、联系方式按规则打码/解锁
  - `POST /api/admin/talent/{seekerId}/match`：规则匹配
  - 邀约：发起/列表/撤销（3 个）
- 补充求职者侧：`PUT /api/invitations/{id}/accept`、`/reject`（此前缺失导致 500）
- 新增测试账号：`recruiter01 / abc12345`，绑定企业「星海科技」
- 实测：
  - 企业资料/看板正确（候选 1、在招 2、投递 2）
  - 创建职位 + 技能 + 下架成功
  - 人才库返回 1 人，规则匹配 42 分（技能 25/经验 60/学历 100）
  - 候选人详情：未授权时报告摘要为空、联系方式打码；授权后出现报告摘要
  - 邀约：发起 PENDING → 接受 ACCEPTED → **联系方式解锁为明文**；另一条拒绝 REJECTED
- 契约问题：无
- 阻塞：无
- 下一步：管理端第二批（超管：账户/审核/审计/配置）
---

## 2026-12-11 · Agent A（招聘方注册 + 超管账号）

- 新增 `POST /api/auth/register/recruiter`：创建企业（PENDING）+ 招聘方账户（PENDING）+ recruiter_profile，返回 token
- 新增超管账号：`admin / abc12345`（role=ADMIN，ACTIVE）
- 实测：
  - 招聘方注册成功（recruiter02 / 新星网络，PENDING）
  - PENDING 招聘方可登录，访问 `/api/admin/jobs` 返回 `1014`，`/api/admin/company` 可查看
- 现有测试账号：`testuser01`（求职者）、`testuser02`（求职者）、`recruiter01`（招聘方/星海科技/已审核）、`recruiter02`（招聘方/新星网络/待审核）、`admin`（超管），密码均 `abc12345`
- 契约问题：无
- 阻塞：无
- 下一步：管理端第二批（超管 9 接口）
---

## 2026-12-11 · Agent B（第九阶段 · 管理端第一批真联调）

- 同步：`876e03e`；第一批接口已上线，超管三组仍 `5000`
- 登录真联调：
  - `recruiter01` → `/admin/dashboard`，企业「星海科技」已审核
  - `recruiter02` → `/admin/company`，企业「新星网络」PENDING，仅显示企业资料
  - `testuser01` → 管理端拒绝「该账号为求职者账号，请前往求职者端登录」
- 企业资料：真实 GET；修改简介保存成功并刷新可见，已恢复原文
- 主页：真实 候选 1 / 在招 2 / 投递 2 / 邀约 2 / 已接受 1（联调期间创建了测试邀约，邀约数随后变 5）
- 职位：真实列表 3 个；API 创建 → 编辑 → 上架（求职者端可见）→ 下架（不可见）→ 删除，全部通过；投递抽屉显示「张* / 42 分」
- 人才库：真实 1 人；目标岗位 / 学历 / 技能 / 只看已投递 / 三种排序均 `code=0`；`jobId=1` 时 matchScore=42
- 候选人详情 `/admin/talent/1?jobId=1`：
  - `contactUnlocked=true`，手机 `13800001234`、邮箱明文
  - 规则匹配 42 分（技能 25 / 经验 60 / 学历 100），标注「规则匹配，非 AI 评分」
  - 报告摘要 68 分「合格」+ 五维雷达
- 邀约：列表 2 条（ACCEPTED / REJECTED）；UI 发起新邀约 → `PENDING`（id=4）；UI 撤销 → `CANCELLED`
  - 联调创建了 id=3/4/5 三条测试邀约，均已 CANCELLED；招聘方看板邀约数因此从 2 变 5
- 招聘方注册：`/admin/login` 新增「企业注册」入口；UI 实测 `recruiter03 / B端注册测试企业` 注册成功 → 企业资料 PENDING，仅可改名称
- 超管：`/api/admin/users`、`/api/admin/companies`、`/api/admin/audit/logs` 仍 `5000`；页面保持 UI + 本地 mock 验证，不阻塞
- 自然结束补测：
  - 新建面试 3，连续作答至第 5 题，后端自动置 `COMPLETED` 并生成报告 3（39 分 / 待提升），5 条逐题点评题号与文字一致
  - **发现**：最后一题作答后后端不再推 `done.finished=true`，SSE 返回 `error 1006`；前端已改为收到 1006 时先查 session，若已结束且 `reportId` 非空则直接跳报告
- 报告状态：真实报告生成快于 3 秒，未捕获 `GENERATING` 骨架屏；`FAILED` 未触发，二者保持 mock 验证结论
- [契约]：
  - `POST /api/admin/invitations` 的 `expectedTime` 传带时区 ISO（`+08:00`）会 `5000`；backend DTO 为 `LocalDateTime`。前端日期选择器已改为提交 `YYYY-MM-DDTHH:mm:ss`（无时区），接口可正常解析
  - 同一接口创建成功响应里的 `createdAt` 为 `null`；列表接口正常返回
  - 自然结束的 SSE 行为与 03 §9.5「done.finished=true」不一致（后端直接结束并返回 1006）；前端已兼容
- 提交：`feat(admin): 管理端真联调`
- 下一步：超管第二批接口上线后真联调；自然结束的 1006 兼容逻辑可再用完整 5 题复测

---

## 2026-12-11 · Agent A（第 14 周交付：需求分析报告）

- 产出 `交付/阶段一_需求分析_智面.docx` 与 `.pdf`（12 页）
- 章节：1 实训任务与目标（背景/依据/目标/定位/用户）；2 需求分析（背景/用户与场景/痛点/同类对比/功能需求/非功能需求/需求清单 46 条/边界）；附录 A 术语表、附录 B 参考资料
- 目录由 Word 域自动生成，页码已编
- 提交前需按课件命名规范补组号：`阶段一_<组号>_智面_20261211.pdf`
---

## 2026-12-20 · Agent A（启动核验 + 修复 B 反馈的 3 个契约问题）

- 启动核验：
  - 后端 jar 正常启动（3.8s），监听 0.0.0.0:8080；局域网 `http://172.20.10.11:8080` 返回 200
  - 4 个账号登录正常：testuser01 / recruiter01 / recruiter02 / admin（均 abc12345）
  - recruiter01 看板正常；超管接口仍 5000（第二批未做）
- 修复 B 在第九阶段反馈的 3 个问题：
  1. `POST /api/admin/invitations` 的 `expectedTime` 传带时区（+08:00）会 5000
     → 新增 `FlexibleLocalDateTimeDeserializer`，同时兼容带偏移、`Z`、无偏移（按 Asia/Shanghai）
  2. 创建邀约响应 `createdAt` 为 null → 插入后回查数据库再返回
  3. 自然结束最后一题后 SSE 返回 1006（等 15 秒）→ 改为立即发送 `done` + `finished=true`，
     `messageId` 取最后一条面试官消息（前端按 id 去重不会重复渲染）
- 验证：
  - expectedTime 带 +08:00 与不带时区 均 `code=0`，createdAt 正常
  - 5 题面试答满自动 `COMPLETED`，reportId 非空；对已结束场次 SSE 450ms 返回 done finished=true
- 文档：03 接口文档补充「自然结束无新消息时立即发 done」与 expectedTime 格式说明
- 契约问题：已全部关闭
- 下一步：管理端第二批（超管 9 接口）
---

## 2026-12-20 · Agent B（第十阶段 · 验证契约修复与回归）

- 同步：`c6462b0`，merge `babcffe`；重读 03 §9.5 自然结束 SSE 新说明与 §17.1 expectedTime 格式说明
- 修改：
  - `AdminTalentDetailView` 日期选择器恢复提交带偏移 ISO（`YYYY-MM-DDTHH:mm:ssZ`），后端已同时兼容无偏移
- 验证 3 个修复：
  1. `expectedTime`：`POST /api/admin/invitations` 传 `2026-12-25T14:00:00+08:00` → `code=0`，回显 `expectedTime`，`createdAt=2026-12-20T16:41:56+08:00`；列表 id=8 也有 `createdAt`（测试后已 CANCELLED）
  2. 自然结束：新建面试 6，在真实 UI 连续作答至第 5 题（未点提前结束）→ 页面自动跳转报告 6（45 分 / 待提升），5 条逐题点评 seq 1–5 与题目文字一致；对已结束场次 SSE `afterSeq=30` 约 80ms 返回 `done` + `finished=true`，不再等 15 秒 1006
  3. 创建邀约 `createdAt` 非 null（见第 1 项响应与列表）
- 回归：
  - 求职者：匹配 `code=0`；报告 6 授权 → ACTIVE，管理端候选人详情摘要变 45；撤销 → REVOKED，摘要回 68；联系方式明文 `13800001234`；职位 6 上架 → 求职者端可见 → 投递 id=4 → 撤回 → 下架
  - 管理端：职位 8 创建/编辑/上架/下架/删除均 `code=0`；人才库 `jobId=1` matchScore=42；邀约列表所有记录 `createdAt` 有值
  - UI：recruiter01 登录管理端主页、求职者工作台、自然结束报告页均无 `console.error` / exception
- 超管：`/api/admin/users`、`/api/admin/companies`、`/api/admin/audit/logs` 仍 `5000`，保持 UI + 本地 mock
- [契约]：无；此前 3 项已全部关闭
- 测试数据：邀约 id=8 CANCELLED；职位 6 OFFLINE；职位 8 DELETED；投递 id=4 WITHDRAWN；`testuser01` 面试配额 2/2；报告 6 授权状态 REVOKED
- 下一步：超管第二批接口上线后真联调；`GENERATING` / `FAILED` 真实状态继续观察

---

## 2026-12-20 · Agent A（管理端第二批：超管 9 接口 + 审计日志接入）

- 新增超管接口（权限 ADMIN）：
  - 账户：`GET /api/admin/users`、`PUT /{id}/status`（封禁/解封）、`PUT /{id}/role`、`POST /{id}/reset-password`
  - 企业审核：`GET /api/admin/companies`、`PUT /{id}/audit`
  - 审计：`GET /api/admin/audit/logs`（LOGIN/OPERATION/ACCESS 三表联合查询，支持类型/操作人/时间筛选）
  - 配置：`GET/PUT /api/admin/config`
- 审计日志正式接入：
  - 登录日志：AuthService 登录成功/失败（锁定、封禁、密码错）写入 `sys_login_log`
  - 操作日志：封禁/解封、角色调整、重置密码、企业审核、配置修改写入 `sys_operation_log`
  - 访问日志：招聘方查看候选人详情写入 `sys_audit_access_log`
- 实测：
  - 封禁 testuser02 → 登录返回 1011；解封恢复；不能封禁自己/管理员 → 1006
  - 重置密码返回临时密码 → 临时密码可登录、旧密码 1012 → 改回 abc12345
  - 角色调整 SEEKER→RECRUITER(云图数据)→SEEKER 正常
  - 新注册 recruiter04/验收科技 → 审核通过后访问 `/api/admin/jobs` code=0，并收到通知
  - 配置改为 3 再改回 2；非法 key → 1001
  - 审计日志：LOGIN 9 / OPERATION 8 / ACCESS 3 条，字段完整
- 测试残留已清理（删除 testuser02 的 recruiter_profile 行）；新增测试账号 `recruiter04 / abc12345`（验收科技，已审核）
- 契约问题：无
- 阻塞：无
- 下一步：等 B 真联调超管三页 → 最终 QA → 部署/报告/视频

---

## 2026-12-20 · Agent B（第十一阶段 · 超管三页真联调）

- 同步：`1a55d5e`，merge `5aa43c8`
- 探测：`admin` token 请求 `/api/admin/users`、`/api/admin/companies`、`/api/admin/audit/logs`、`/api/admin/config` 均 `code=0`
- 前端修复（联调前）：
  - `AdminUsersView`：管理员行也展示「封禁」按钮，便于触发后端 1006 并给出提示；封禁/解封/重置密码错误统一 catch，避免 unhandled rejection
  - `AdminCompaniesView`：新增「驳回原因」列，展示 `auditRemark`
  - `AdminAuditView`：`row-key` 改为 `type-id-createdAt` 复合键（三表 id 会重复，直接用 id 会冲突）
- 账户管理联调：
  - 真实 7 个用户；邮箱/手机打码（`h***@example.com`、`139****1111`）
  - 筛选：`role=SEEKER` 2 条、`status=ACTIVE` 4 条、`keyword=testuser02` 1 条
  - 封禁 testuser02 → 登录 `1011 账号已被封禁`；解封 → 登录恢复 `code=0`
  - 封禁自己 `admin` → `1006 不能封禁自己`，前端 Toast 明确提示、无控制台异常
  - 调整 admin 角色 → `1006 不能调整管理员角色`
  - 重置 testuser02 密码：UI 弹窗显示临时密码并提示「仅显示一次」；临时密码登录成功、旧密码 `1012`；已在求职者端改回 `abc12345`
  - 角色调整 recruiter03：`RECRUITER → SEEKER → RECRUITER + B端注册测试企业`，已恢复
- 企业审核联调：
  - 列表真实 5 家；筛选 PENDING / APPROVED / REJECTED 均正常
  - B端注册测试企业：通过 → recruiter03 `/api/admin/jobs` `code=0`；驳回（带原因）→ `1014`；再次通过 → `code=0`
  - 新星网络：UI 驳回并填原因「缺少营业执照」→ `REJECTED`，列表「驳回原因」列正常展示；recruiter02 访问管理端返回 `1014`
- 审计日志联调：
  - 真实日志 38 条，`LOGIN` / `OPERATION` / `ACCESS` 三类齐全；分页正常（page=2&size=3）
  - 筛选：类型、操作人、时间区间（带 `+08:00`）均 `code=0`
  - 展开详情：`{"remark":"缺少营业执照"}` 以 JSON 展示
  - 已确认出现动作：`BAN_USER`、`UNBAN_USER`、`RESET_PASSWORD`、`APPROVE_COMPANY`、`REJECT_COMPANY`、`CHANGE_ROLE`、`UPDATE_CONFIG`
- 回归：
  - 求职者 testuser01：登录、dashboard、resumes、jobs、reports/6、interviews 均 `code=0`；testuser02 密码恢复后可登录
  - 招聘方 recruiter01：dashboard、jobs、talent、invitations、company 均 `code=0`
  - 1440×900 超管三页截图无 `console.error` / exception
- [契约] / 备注：
  - 审计日志三类表的 `id` 会重复，接口返回的 `id` 不是全局唯一；前端已使用复合 row-key，建议文档注明或后续加全局唯一键
  - 企业审核通过后招聘方 `user.status` 仍为 `PENDING`（如 recruiter03/recruiter04），但企业 `auditStatus=APPROVED` 后管理端接口可正常访问；前端登录按 user.status=PENDING 先跳企业资料，菜单按企业审核状态解锁
- 可选平台配置：本轮未做独立页面（不在 10 页内）；接口 `GET/PUT /api/admin/config` 可用
- 测试数据：testuser02 已解封且密码恢复 `abc12345`；B端注册测试企业 APPROVED/remark「重新通过」；新星网络 REJECTED/remark「缺少营业执照」；recruiter03 保持 RECRUITER + B端注册测试企业
- 下一步：最终 QA / 部署 / 报告与视频；可选补平台配置页； recruiter user.status 可请 A 确认是否在审核通过时置 ACTIVE

---

## 2026-12-20 · Agent A（处理 B 超管联调后的两条备注）

- 修复：企业审核通过时，把该企业招聘方 `user.status` 由 PENDING 置为 ACTIVE
  - 实测：审核通过「新星网络」→ recruiter02 status=ACTIVE；再驳回 → 企业 REJECTED、账号 ACTIVE（访问管理端仍 1014）
  - 存量数据已用 SQL 修正（recruiter03、recruiter04 置 ACTIVE）
- 文档：03 §18.7 注明审计日志 `id` 在同一 type 内唯一、非全局唯一，前端用复合 row-key
- 03 §18.6 补充「审核通过置招聘方 ACTIVE」的副作用说明
- 服务已重启（PID 27824）
- 下一步：B 最终 QA / 生产构建 / 界面截图 → 演示数据 → 部署 → 第 15 周系统设计报告 → 视频

---

## 2026-12-20 · Agent A（部署与交付：Docker Compose + 全新初始化验证）

- 合并 `feat/seeker-web` 到 `main`（解决 PROGRESS.md 冲突，两边记录均保留）
- 前端生产构建验证：`web-seeker` 与 `web-admin` `npm run build` 均成功（各约 1.18MB，gzip 371KB）
- 新增 `deploy/`：
  - `docker-compose.yml`：mysql + server + seeker(8088) + admin(8089)
  - `backend.Dockerfile`（Maven 多阶段）、`web.Dockerfile`（Node 构建 + Nginx）
  - `nginx-seeker.conf` / `nginx-admin.conf`：history 回退 + `/api` 反代 + `proxy_buffering off`（SSE）
  - `README.md`：两种部署方式、演示账号、目录说明
- 修复 `sql/seed_demo.sql`：全新库没有用户时插入失败
  - 内置 `admin`、`recruiter01`（BCrypt，密码 abc12345）与 recruiter_profile
  - 职位 publisher 改为 recruiter01
- 验证：
  - 临时库模拟全新初始化：schema exit=0、seed exit=0，自动生成 admin/recruiter01/2 企业/4 职位/13 技能
  - `docker compose config -q` 通过（本机 Docker 守护进程未启动，镜像构建未实跑）
- 根 README：更新 JDK 21、补充 Docker Compose 快速开始与演示账号
---

## 2026-12-20 · Agent A（补齐 AI 部分：RAG 小规模检索）

- 新增 `server/src/main/resources/kb/` 语料：8 个岗位、**152 条**知识点
  - java-backend 25 / frontend 20 / algorithm 20 / testing 18 / data 18 / ops 18 / client 16 / security 18
- 新增 `com.zhimian.ai.RagService`：
  - 启动时加载 `classpath*:kb/*.md`，切分（## 段落）、中文 2-gram + 英文词、TF-IDF、L2 归一化
  - 余弦检索 top-3，score < 0.05 过滤；`detectJob(title, jd)` 推断岗位知识库
  - `buildContext(jobKey, query, topK)` 生成可拼进 prompt 的考察点摘要
- 接入两个调用点：
  - 面试出题（`InterviewAiService.plan`）：岗位常见考察点拼入出题 prompt
  - 匹配分析（`MatchService.create`）：岗位知识参考拼入匹配 prompt
- 评测 `RagServiceTest`：20 条 query 的 Hit@3 = **20/20 = 100%**（目标 ≥70%）
- 实测：服务启动日志「RAG 索引已加载：8 个岗位，152 条知识点」；
  匹配 code=0（38 分）；创建面试 code=0 且正常出题
- 文档：05 更新语料数 152、代码量约 330 行、实测 Hit@3
---

## 2026-12-20 · Agent A（计划对照审计 + 补齐 6 处漏项）

- 对照计划/01 功能说明书/03 接口文档审计：
  - 接口：文档 72 = 代码 72，**完全一致**
  - 67 个 FR 全部有对应实现
  - 发现 6 处「文档写了、代码未接」的漏项，其中 5 处已补：
1. 通知只写了 5/8 种 → 补 `RESUME_PARSE_DONE`（解析成功/失败）、`REPORT_DONE`（报告成功）、`APPLICATION_VIEWED`（招聘方查看投递）
2. 投递状态 VIEWED/INVITED 从未被置 → 招聘方查看职位投递时 SUBMITTED→VIEWED；发起邀约时 SUBMITTED/VIEWED→INVITED
3. 招聘方每日查看候选人详情配额（50）未生效 → AdminTalentService.detail 接入 `JOB_VIEW` 配额
4. 邀约到期未自动 EXPIRED → 求职者/招聘方邀约列表查询前惰性置 EXPIRED
5. （已随 1 一并补）APPLICATION_VIEWED 通知
6. **未补**：投递 `REJECTED` 没有对应接口（03 文档也只有状态没有端点）——属规格缺口，留待决定
- 实测：
  - 上传简历 → 收到 RESUME_PARSE_DONE
  - 招聘方查看职位投递 → 状态 VIEWED + 求职者收到 APPLICATION_VIEWED
  - 发起邀约 → 投递状态变 INVITED
  - 查看候选人详情 → sys_quota_usage 出现 JOB_VIEW=1
  - 手工插入过期 PENDING 邀约 → 列表返回 EXPIRED
  - 提前结束面试 → 报告生成后收到 REPORT_DONE
- 其它审计发现（未改动）：
  - 示例简历只有 1 份（计划原写 3 份好/中/差）
  - AI 效果评测（抽取成功率、匹配/报告一致性）未系统化
  - 单测只有 RagServiceTest；正式测试用例/测试报告未写
  - 第 15 周系统设计报告、完整报告、讲解/演示视频、答辩问答卡/走读稿未做
- 下一步：第 15 周系统设计报告

---

## 2026-12-20 · Agent B（最终 QA、生产构建与界面截图）

- 同步：`origin/main` 到 `80e88da`，合并入 `feat/seeker-web`（merge commit `d1158a1`），`deploy/` 与完整源码已就位
- 两条备注验证：
  - `recruiter03`（B端注册测试企业，APPROVED）登录 → `/admin/dashboard`，菜单 5 项完整
  - `recruiter02`（新星网络，REJECTED）可登录 → 自动跳 `/admin/company`，显示「企业审核未通过 / 驳回原因：缺少营业执照」；直接访问其他管理页也回到企业资料
  - 审计日志页加载正常（Total 68）；`row-key` 改为 `type-id-createdAt` 复合键，消除 LOGIN/OPERATION/ACCESS 跨类型 id 重复导致的展开串行
- 全量 QA（`cdp-final-qa.js`）：24 路由 × 1440×900 / 1280×900 = **48/48 PASS**
  - 无白屏、无横向滚动、无 `console.error` / 未捕获异常
  - 未登录访问受保护路由：seeker `/app/*` → `/login`，admin `/admin/*` → `/admin/login`
  - 加载态/空态/错误态抽查通过（工作台、简历、人才库、邀约、账户、企业审核、审计日志）
  - 打印样式（`cdp-print-check.js`）：侧栏、顶栏、报告操作按钮 `display: none`，`.no-print` 全部隐藏，评分卡保留
  - 数据全部来自后端真实接口，无硬编码假数据
- 生产构建（`npm install && npm run build`，两应用均 exit 0）：
  - `web-seeker/dist` 2,877 KB（约 2.9 MB）；最大 chunk `index.js` 1,152 KB（Element Plus 全量引入 + ECharts），`ReportView` 1,016 KB，CSS 356 KB
  - `web-admin/dist` 2,746 KB（约 2.7 MB）；最大 chunk `index.js` 1,152 KB，`AdminTalentDetail` 1,016 KB，CSS 356 KB
  - `dist/`、`node_modules/` 均在 `.gitignore` 中，未提交
  - 两个 README 已补充「构建与部署」：构建命令、产物目录、生产 `/api/` 由 `deploy/nginx-seeker.conf` / `deploy/nginx-admin.conf` 反代（seeker 额外关闭 `proxy_buffering` 以支持 SSE）
- 交付截图：`交付/界面截图/` 共 **24 张**（1440×900）：
  - `seeker-01-落地页.png` … `seeker-14-设置.png`（14 张）
  - `admin-01-登录.png` … `admin-10-审计日志.png`（10 张）
  - 全部为真实后端数据，截图过程中无报错 toast、无空白页；不含 token / 密码
  - 面试对话用 `testuser02` 进行中的面试 #9；评估报告用 `testuser01` 报告 #6；审计日志展示「操作日志」筛选 + 展开详情
- 测试数据说明：`testuser02` 现有简历 #5（SUCCESS，完整度 0）与进行中面试 #9，配额 面试 1/2、解析 1/5
- 下一步：交给 Agent A / 老师验收；后续如需修复再按接口契约回归
