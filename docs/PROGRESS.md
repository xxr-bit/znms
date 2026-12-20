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

## 2026-12-20 · Agent A（处理 B 超管联调后的两条备注）

- 修复：企业审核通过时，把该企业招聘方 `user.status` 由 PENDING 置为 ACTIVE
  - 实测：审核通过「新星网络」→ recruiter02 status=ACTIVE；再驳回 → 企业 REJECTED、账号 ACTIVE（访问管理端仍 1014）
  - 存量数据已用 SQL 修正（recruiter03、recruiter04 置 ACTIVE）
- 文档：03 §18.7 注明审计日志 `id` 在同一 type 内唯一、非全局唯一，前端用复合 row-key
- 03 §18.6 补充「审核通过置招聘方 ACTIVE」的副作用说明
- 服务已重启（PID 27824）
- 下一步：B 最终 QA / 生产构建 / 界面截图 → 演示数据 → 部署 → 第 15 周系统设计报告 → 视频