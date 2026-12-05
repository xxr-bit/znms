# 智面 · API 契约 v1.0（冻结）

> 作者：Agent A　｜　状态：**FROZEN**
> 本文档是前后端接口的**唯一来源**。任何字段增删改必须先改本文档并经用户确认。
> 变更记录见 `contracts/CHANGELOG.md`。

---

## 0. 通用约定

| 项 | 约定 |
|---|---|
| Base URL | `/api` |
| 认证 | `Authorization: Bearer <jwt>` |
| 响应体 | `{ code, message, data, traceId }`，`code=0` 为成功 |
| 分页请求 | `?page=1&size=10` |
| 分页响应 | `data: { list, total, page, size }` |
| 时间 | ISO 8601，`2026-12-05T20:30:00+08:00` |
| 字段命名 | lowerCamelCase |
| 空值 | `null`，不返回空字符串代替 |
| 布尔 | `true/false` |

---

## 1. 认证

### 1.1 注册

```
POST /api/auth/register
```

**请求**
```json
{ "username": "zhangsan", "email": "a@b.com", "password": "abc12345" }
```

**响应 data**
```json
{
  "token": "eyJhbGciOi...",
  "user": {
    "id": 2, "username": "zhangsan", "email": "a@b.com",
    "phone": null, "realName": null, "role": "SEEKER",
    "status": "ACTIVE", "avatarUrl": null
  }
}
```

**错误**：`1001` 参数错误 / `1010` 用户名或邮箱已存在

### 1.2 登录

```
POST /api/auth/login
```

**请求**
```json
{ "account": "zhangsan", "password": "abc12345" }
```
> `account` 可为用户名或邮箱。

**响应 data**：同注册。

**错误**：`1012` 账号或密码错误 / `1011` 已封禁 / `1013` 已锁定（`message` 含剩余分钟）

### 1.3 登出

```
POST /api/auth/logout
```
**响应 data**：`null`

### 1.4 当前用户

```
GET /api/auth/me
```
**响应 data**：`User` 对象（见 §2.1）

---

## 2. 用户、档案与隐私

### 2.1 对象：User

```json
{
  "id": 2,
  "username": "zhangsan",
  "email": "a@b.com",
  "phone": "138****1234",
  "realName": "张三",
  "role": "SEEKER",
  "status": "ACTIVE",
  "avatarUrl": null
}
```
> 本人查看时 `phone` 为完整值；他人查看为打码值。

### 2.2 获取档案

```
GET /api/profile
```
**响应 data**
```json
{
  "targetPosition": "Java后端开发",
  "yearsExp": 0.5,
  "educationLevel": "本科",
  "city": "济南",
  "techDirection": "Java",
  "selfIntro": null
}
```

### 2.3 更新档案

```
PUT /api/profile
```
**请求**：同 §2.2 字段，全部可选，只传要改的。
**响应 data**：更新后的档案。

### 2.4 获取隐私设置

```
GET /api/privacy
```
**响应 data**
```json
{ "resumePublic": false, "allowReportView": false, "allowContactView": false }
```

### 2.5 更新隐私设置

```
PUT /api/privacy
```
**请求**：`{ "resumePublic": true }`（任意子集）
**响应 data**：更新后的完整设置。

### 2.6 修改密码

```
PUT /api/account/password
```
**请求**
```json
{ "oldPassword": "abc12345", "newPassword": "xyz98765" }
```
**响应 data**：`null`
**副作用**：改密成功后，所有旧 token 失效，需重新登录
**错误**：`1001` 原密码错误

---

## 3. 简历

### 3.1 对象：Resume（列表项）

```json
{
  "id": 10,
  "title": "Java后端-2026",
  "fileName": "cv.pdf",
  "fileType": "pdf",
  "fileSize": 204800,
  "parseStatus": "SUCCESS",
  "parseError": null,
  "isDefault": true,
  "completenessScore": 78,
  "completenessLabel": "良好",
  "createdAt": "2026-12-05T10:00:00+08:00",
  "updatedAt": "2026-12-05T10:05:00+08:00"
}
```

`completenessLabel` 取值：`待完善` / `一般` / `良好` / `优秀`

### 3.2 简历列表

```
GET /api/resumes
```
**响应 data**
```json
{
  "list": [ /* Resume[] */ ],
  "total": 2, "page": 1, "size": 10
}
```

### 3.3 上传简历

```
POST /api/resumes/upload
Content-Type: multipart/form-data
```

| 字段 | 类型 | 必填 | 说明 |
|---|---|:--:|---|
| `file` | file | 是 | PDF 或 DOCX，≤10MB |
| `title` | string | 否 | 不传则用文件名（去扩展名） |

**响应 data**：`Resume`（`parseStatus` 初始为 `PENDING`）
**错误**：`1007` 类型/大小不合规 / `1005` 解析配额已用完 / `1010` 已达 10 份上限

### 3.4 简历详情

```
GET /api/resumes/{id}
```
**响应 data**
```json
{
  "id": 10,
  "title": "Java后端-2026",
  "fileName": "cv.pdf",
  "parseStatus": "SUCCESS",
  "isDefault": true,
  "completenessScore": 78,
  "completenessLabel": "良好",
  "basic": {
    "fullName": "张三", "phone": "13800001234", "email": "a@b.com",
    "city": "济南", "yearsExp": 0.5, "educationLevel": "本科",
    "jobIntention": "Java后端", "selfEvaluation": "..."
  },
  "educations": [
    { "id": 1, "school": "XX大学", "major": "软件工程", "degree": "本科",
      "startDate": "2022-09", "endDate": "2026-06", "description": "", "sortOrder": 0 }
  ],
  "experiences": [
    { "id": 1, "company": "XX科技", "position": "后端实习生",
      "startDate": "2025-07", "endDate": "2025-09",
      "description": "...", "achievements": "...", "sortOrder": 0 }
  ],
  "projects": [
    { "id": 1, "projectName": "校园二手平台", "roleName": "后端负责人",
      "startDate": "2025-03", "endDate": "2025-06",
      "description": "...", "techStack": "Spring Boot,MySQL",
      "achievements": "...", "sortOrder": 0 }
  ],
  "skills": [
    { "id": 1, "skillName": "Java", "level": "熟悉", "sortOrder": 0 }
  ],
  "createdAt": "...", "updatedAt": "..."
}
```
> 本人查看时 `basic.phone` / `basic.email` 为完整值。

### 3.5 更新简历

```
PUT /api/resumes/{id}
```
**请求**：整体替换结构化内容（前端提交完整表单）
```json
{
  "title": "Java后端-2026",
  "basic": { ... },
  "educations": [ { "school": "...", "major": "...", "degree": "...", "startDate": "2022-09", "endDate": "2026-06", "description": "", "sortOrder": 0 } ],
  "experiences": [ ... ],
  "projects": [ ... ],
  "skills": [ { "skillName": "Java", "level": "熟悉", "sortOrder": 0 } ]
}
```
> 子项不传 `id` 视为新增；传 `id` 为更新；**未出现在数组中的子项视为删除**。
**响应 data**：同 §3.4
**副作用**：重新计算 `completenessScore`

### 3.6 删除简历

```
DELETE /api/resumes/{id}
```
**响应 data**：`null`
**副作用**：若删除的是默认简历，最新一份自动成为默认；已投递记录保留，但招聘方看到「该简历已被删除」占位
**错误**：`1006` 存在 `IN_PROGRESS` 的面试引用该简历（提示「该简历有进行中的面试」）；`1006` 简历处于 `PARSING` 状态

### 3.7 设为默认

```
PUT /api/resumes/{id}/default
```
**响应 data**：`null`

### 3.8 查询解析状态（轮询）

```
GET /api/resumes/{id}/status
```
**响应 data**
```json
{ "parseStatus": "PARSING", "parseError": null, "completenessScore": null }
```

### 3.9 重试解析

```
POST /api/resumes/{id}/retry-parse
```
**响应 data**：`null`
**错误**：`1005` 解析配额已用完 / `1006` 当前状态不允许（非 FAILED）

---

## 4. 职位

### 4.1 对象：JobBrief

```json
{
  "id": 3,
  "title": "Java后端开发",
  "company": { "id": 1, "name": "XX科技", "industry": "互联网", "scale": "100-499人", "city": "济南" },
  "city": "济南",
  "salaryMin": 8000,
  "salaryMax": 12000,
  "expRequired": "1-3年",
  "educationRequired": "本科",
  "skills": ["Java", "Spring Boot", "MySQL"],
  "publishedAt": "2026-12-01T09:00:00+08:00",
  "applied": false,
  "applicationStatus": null
}
```

`applicationStatus` 取值：`null` / `SUBMITTED` / `VIEWED` / `INVITED` / `REJECTED` / `WITHDRAWN`

`expRequired` 取值：`不限` / `应届` / `1年以内` / `1-3年` / `3-5年` / `5年以上`
`educationRequired` 取值：`不限` / `大专` / `本科` / `硕士` / `博士`

### 4.2 职位列表

```
GET /api/jobs?page=1&size=10&keyword=&city=&expRequired=
```

| 参数 | 说明 |
|---|---|
| `keyword` | 匹配职位名或技能，可选 |
| `city` | 精确匹配，可选 |
| `expRequired` | 可选 |

**响应 data**：分页的 `JobBrief[]`

### 4.3 职位详情

```
GET /api/jobs/{id}
```
**响应 data**：`JobBrief` + `description`（JD 全文）+ `headcount`
**错误**：`1004` 职位不存在或已下架

---

## 5. 投递

### 5.1 投递

```
POST /api/applications
```
**请求**
```json
{ "jobId": 3, "resumeId": 10 }
```
**响应 data**
```json
{ "id": 21, "jobId": 3, "resumeId": 10, "status": "SUBMITTED", "createdAt": "..." }
```
**错误**：`1010` 已投递过 / `1004` 职位不存在 / `1006` 简历不可用（未解析成功）
> **再次投递规则**：若该 (职位, 求职者) 已有 `WITHDRAWN` 记录，则复用原记录，状态改回 `SUBMITTED`，`updatedAt` 更新，**不报 `1010`**。其余状态一律 `1010`。

### 5.2 我的投递

```
GET /api/applications?page=1&size=10
```
**响应 data**
```json
{
  "list": [
    {
      "id": 21,
      "job": { "id": 3, "title": "Java后端开发",
               "company": { "id": 1, "name": "XX科技" } },
      "resumeId": 10,
      "status": "SUBMITTED",
      "matchScore": 72,
      "createdAt": "..."
    }
  ],
  "total": 1, "page": 1, "size": 10
}
```

### 5.3 撤回投递

```
PUT /api/applications/{id}/withdraw
```
**响应 data**：`null`
**错误**：`1006` 当前状态不可撤回

---

## 6. 匹配分析

### 6.1 创建匹配

```
POST /api/match
```
**请求**
```json
{
  "resumeId": 10,
  "jobId": 3,
  "jdText": null
}
```
> `jobId` 与 `jdText` 二选一；都传时以 `jdText` 为准。

**响应 data**：`MatchResult`（同步返回，可能耗时 3–15 秒）

```json
{
  "id": 5,
  "resumeId": 10,
  "jobId": 3,
  "totalScore": 78,
  "grade": "较匹配",
  "dimensions": { "skill": 82, "experience": 70, "education": 80, "project": 75 },
  "hits": ["Java", "Spring Boot", "MySQL"],
  "gaps": ["缺少容器化经验", "缺少高并发项目"],
  "suggestions": ["补充一个使用 Docker 部署的项目", "准备一个高并发场景的案例"],
  "model": "deepseek-flash",
  "createdAt": "..."
}
```
**错误**：`1009` AI 服务异常 / `1006` 简历未解析成功

### 6.2 查询匹配结果

```
GET /api/match/{id}
```
**响应 data**：同 §6.1

---

## 7. 模拟面试

### 7.1 对象：InterviewSession

```json
{
  "id": 1,
  "resumeId": 10,
  "jobId": 3,
  "jobTitle": "Java后端开发",
  "interviewType": "TECH",
  "difficulty": "MID",
  "questionCount": 5,
  "status": "IN_PROGRESS",
  "currentSeq": 2,
  "reportId": null,
  "startedAt": "...",
  "endedAt": null
}
```

### 7.2 创建面试

```
POST /api/interviews
```
**请求**
```json
{
  "resumeId": 10,
  "jobId": 3,
  "jdText": null,
  "interviewType": "TECH",
  "difficulty": "MID",
  "questionCount": 5
}
```
> `jobId` 与 `jdText` 至少传一个。

**响应 data**：`InterviewSession`（`status=IN_PROGRESS`）
**错误**：`1005` 今日面试次数已用完 / `1006` 简历未解析成功

> **创建成功后，后端立即异步生成第 1 题。前端应立即打开 §7.5 的 SSE 拉取。**

### 7.3 面试详情

```
GET /api/interviews/{id}
```
**响应 data**：`InterviewSession`

### 7.4 历史消息（刷新恢复用）

```
GET /api/interviews/{id}/messages
```
**响应 data**
```json
{
  "session": { /* InterviewSession */ },
  "messages": [
    {
      "id": 101,
      "questionId": 45,
      "seqNo": 1,
      "speaker": "INTERVIEWER",
      "content": "请介绍一下你最近做的一个项目。",
      "isFollowUp": false,
      "createdAt": "..."
    },
    {
      "id": 102,
      "questionId": 45,
      "seqNo": 2,
      "speaker": "CANDIDATE",
      "content": "我最近做的是...",
      "isFollowUp": false,
      "createdAt": "..."
    }
  ]
}
```

### 7.5 流式拉取面试官消息（SSE）

```
GET /api/interviews/{id}/stream?token=<jwt>
```

> EventSource 不能自定义请求头，故 token 放 query。

**响应头（服务端必须设置）**
```
Content-Type: text/event-stream
Cache-Control: no-cache
X-Accel-Buffering: no
```

**连接约定**

| 项 | 约定 |
|---|---|
| 心跳 | 每 15 秒发送注释行 `:ping` |
| 客户端超时 | 连续 60 秒无事件 → 关闭并提示重试 |
| 并发 | 同一 session 只允许一条活跃流；新连接顶掉旧连接 |
| 重连 | 客户端禁止自动重连，必须显式 `close()` |
| 空窗 | `POST /answers` 后 0–2 秒可能无输出，前端显示「面试官正在思考…」 |

**服务端行为**：若存在「已排队但尚未推送完」的面试官消息，则流式推送；否则立即返回 `error` 事件（`code=1006`）。

**事件**
```
event: token
data: {"text":"你"}

event: token
data: {"text":"好"}

event: done
data: {
  "messageId": 103,
  "questionId": 45,
  "action": "FOLLOW_UP",
  "finished": false,
  "currentSeq": 2
}

event: error
data: {"code":1009,"message":"AI 服务异常"}
```

| 字段 | 说明 |
|---|---|
| `action` | `FOLLOW_UP` 追问 / `NEXT` 下一题 / `SKIP` 跳过 |
| `finished` | `true` 表示面试已结束，前端跳转报告 |
| `currentSeq` | 当前进度 |

> 连接在 `done` 或 `error` 后由服务端关闭；前端需主动 `close()`。

### 7.6 提交作答

```
POST /api/interviews/{id}/answers
```
**请求**
```json
{ "content": "我最近做的项目是..." }
```

**响应 data**
```json
{ "messageId": 102, "queued": true }
```

> 提交成功后，后端异步生成下一条面试官消息。前端随后打开 §7.5 SSE。
> **注意**：提交与 SSE 之间可能有 0–2 秒空窗，前端应显示「面试官正在思考…」。

**错误**：`1006` 面试已结束 / `1001` 内容长度不合法 / `1009` AI 服务异常

### 7.7 提前结束

```
POST /api/interviews/{id}/finish
```
**响应 data**
```json
{ "sessionId": 1, "status": "ABORTED", "reportId": 7 }
```
> 后端立即创建 `GENERATING` 状态的报告并返回 `reportId`。
**错误**：`1006` 面试已结束

### 7.8 面试历史

```
GET /api/interviews?page=1&size=10
```
**响应 data**
```json
{
  "list": [
    {
      "id": 1, "jobTitle": "Java后端开发", "interviewType": "TECH",
      "difficulty": "MID", "questionCount": 5, "status": "COMPLETED",
      "reportId": 7, "overallScore": 76, "grade": "良好",
      "startedAt": "...", "endedAt": "..."
    }
  ],
  "total": 1, "page": 1, "size": 10
}
```

### 7.9 删除面试记录

```
DELETE /api/interviews/{id}
```
**响应 data**：`null`
> **副作用**：面试记录软删除（`deleted_at` 置值）；其报告一并隐藏；该报告所有授权置为 `REVOKED`。
> **注意**：删除后不可恢复（本期不提供恢复入口）。

---

## 8. 报告

### 8.1 对象：Report

```json
{
  "id": 7,
  "sessionId": 1,
  "status": "SUCCESS",
  "overallScore": 76,
  "grade": "良好",
  "dimensions": {
    "professional": 80, "expression": 72, "project": 78,
    "match": 74, "adaptability": 70
  },
  "summary": "整体表现良好……",
  "improvements": [
    { "priority": "高", "content": "回答项目问题时补充量化结果" },
    { "priority": "中", "content": "技术细节可以更深入" }
  ],
  "recommendations": ["复习 JVM 内存模型", "练习 STAR 法则表达"],
  "questions": [
    {
      "questionId": 45, "seqNo": 1,
      "questionText": "请介绍一下你最近做的一个项目。",
      "score": 80,
      "highlights": "结构清晰，有背景介绍",
      "issues": "缺少量化结果",
      "referencePoints": "应包含：项目背景、你的角色、技术选型、难点、结果数据"
    }
  ],
  "grants": [
    { "companyId": 1, "companyName": "XX科技", "status": "ACTIVE", "grantedAt": "..." }
  ],
  "createdAt": "..."
}
```

### 8.2 获取报告

```
GET /api/reports/{id}
```
**响应 data**：`Report`
> `status=GENERATING` 时，除 `id/status` 外其余字段为 `null`。
> **无授权时 `grants` 返回 `[]`，不返回 `null`。**
> 面试记录已删除时返回 `1004`。

### 8.3 重试生成

```
POST /api/reports/{id}/retry
```
**响应 data**：`null`
**错误**：`1006` 非 FAILED 状态

### 8.4 可授权的企业列表

```
GET /api/companies/visible
```
**响应 data**
```json
[ { "id": 1, "name": "XX科技", "industry": "互联网", "city": "济南" } ]
```
> 返回已通过审核的企业。

### 8.5 授权报告给企业

```
POST /api/reports/{id}/grants
```
**请求**
```json
{ "companyIds": [1, 2] }
```
**响应 data**：更新后的 `grants` 数组
**错误**：`1006` 全局「允许查看报告」未开启

### 8.6 撤销授权

```
DELETE /api/reports/{id}/grants/{companyId}
```
**响应 data**：更新后的 `grants` 数组

---

## 9. 邀约（求职者视角）

### 9.1 邀约列表

```
GET /api/invitations?page=1&size=10&status=
```
**响应 data**
```json
{
  "list": [
    {
      "id": 9,
      "job": { "id": 3, "title": "Java后端开发" },
      "company": { "id": 1, "name": "XX科技", "city": "济南" },
      "message": "希望和你聊聊后端岗位",
      "expectedTime": "2026-12-10T14:00:00+08:00",
      "status": "PENDING",
      "expiresAt": "2026-12-12T14:00:00+08:00",
      "createdAt": "..."
    }
  ],
  "total": 1, "page": 1, "size": 10
}
```

### 9.2 接受邀约

```
PUT /api/invitations/{id}/accept
```
**响应 data**：`null`
**错误**：`1006` 非 PENDING / 已过期

### 9.3 拒绝邀约

```
PUT /api/invitations/{id}/reject
```
**请求**（可选）
```json
{ "reason": "暂不考虑该岗位" }
```
**响应 data**：`null`

---

## 10. 通知

### 10.1 通知列表

```
GET /api/notifications?page=1&size=10&unreadOnly=false
```
**响应 data**
```json
{
  "list": [
    {
      "id": 1, "type": "REPORT_DONE", "title": "报告生成完成",
      "content": "你的模拟面试报告已生成",
      "bizType": "REPORT", "bizId": 7,
      "isRead": false, "createdAt": "..."
    }
  ],
  "total": 1, "page": 1, "size": 10
}
```

### 10.2 未读数

```
GET /api/notifications/unread-count
```
**响应 data**
```json
{ "notification": 3, "invitation": 2 }
```

### 10.3 标记已读

```
PUT /api/notifications/{id}/read
PUT /api/notifications/read-all
```
**响应 data**：`null`

---

## 11. 工作台

```
GET /api/dashboard
```

**响应 data**
```json
{
  "hasResume": true,
  "defaultResumeId": 10,
  "quota": { "interviewUsed": 1, "interviewLimit": 2, "parseUsed": 2, "parseLimit": 5 },
  "recentInterviews": [
    { "id": 1, "jobTitle": "Java后端开发", "overallScore": 76, "grade": "良好",
      "status": "COMPLETED", "reportId": 7, "startedAt": "..." }
  ],
  "unreadInvitations": 2,
  "unreadNotifications": 3
}
```

---

## 12. 管理端接口（Agent A 使用，Agent B 无需实现）

仅列路径，字段级契约由 A 维护。

| 方法 | 路径 | 用途 |
|---|---|---|
| GET | `/api/admin/dashboard` | 管理端汇总 |
| GET/PUT | `/api/admin/company` | 企业资料 |
| GET/POST | `/api/admin/jobs` | 职位列表/创建 |
| PUT | `/api/admin/jobs/{id}` | 编辑 |
| PUT | `/api/admin/jobs/{id}/status` | 上下架 |
| DELETE | `/api/admin/jobs/{id}` | 删除 |
| GET | `/api/admin/jobs/{id}/applications` | 该职位投递 |
| GET | `/api/admin/talent` | 人才库 |
| GET | `/api/admin/talent/{seekerId}` | 候选人详情 |
| POST | `/api/admin/talent/{seekerId}/match` | 规则匹配 |
| POST | `/api/admin/invitations` | 发起邀约 |
| GET | `/api/admin/invitations` | 邀约列表 |
| PUT | `/api/admin/invitations/{id}/cancel` | 撤销邀约 |
| GET | `/api/admin/users` | 账户管理 |
| PUT | `/api/admin/users/{id}/status` | 封禁/解封 |
| PUT | `/api/admin/users/{id}/role` | 改角色 |
| POST | `/api/admin/users/{id}/reset-password` | 重置密码 |
| GET | `/api/admin/companies` | 企业审核列表 |
| PUT | `/api/admin/companies/{id}/audit` | 审核 |
| GET | `/api/admin/audit/logs` | 审计日志 |

---

## 13. 变更流程

1. 任何人发现需要改契约 → 在 `PROGRESS.md` 写 `[契约]` 条目
2. Agent A 修改本文件 + 更新 `CHANGELOG.md`
3. 用户确认
4. 双方同步后各自改代码
5. **禁止先改代码后补契约**

---

## 14. 变更记录

见 `contracts/CHANGELOG.md`。