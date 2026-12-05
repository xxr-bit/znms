# 智面 · 前后端接口文档

> **版本 v2.0（FROZEN）**　｜　作者：Agent A　｜　适用范围：Agent A（后端/管理端）＋ Agent B（求职者端）
> **本文档是接口的唯一来源。** 与任何其他文档冲突时，以本文档为准。
> 业务规则见 `docs/00_AgentB开发对接说明书.md`；AI 实现见 `docs/03_AI功能设计.md`。

---

## 目录

- [0. 文档约定](#0-文档约定)
- [1. 通用规范](#1-通用规范)
- [2. 公共数据对象](#2-公共数据对象)
- [3. 认证](#3-认证)
- [4. 用户与隐私](#4-用户与隐私)
- [5. 简历](#5-简历)
- [6. 职位（求职者视角）](#6-职位求职者视角)
- [7. 投递](#7-投递)
- [8. 匹配分析](#8-匹配分析)
- [9. 模拟面试](#9-模拟面试)
- [10. 评估报告](#10-评估报告)
- [11. 邀约（求职者视角）](#11-邀约求职者视角)
- [12. 通知](#12-通知)
- [13. 工作台](#13-工作台)
- [14. 管理端 · 企业](#14-管理端--企业)
- [15. 管理端 · 职位](#15-管理端--职位)
- [16. 管理端 · 人才库](#16-管理端--人才库)
- [17. 管理端 · 邀约](#17-管理端--邀约)
- [18. 管理端 · 超管](#18-管理端--超管)
- [19. 枚举总表](#19-枚举总表)
- [20. 错误码总表](#20-错误码总表)
- [21. 状态机总表](#21-状态机总表)
- [22. 变更记录](#22-变更记录)

---

## 0. 文档约定

| 记号 | 含义 |
|---|---|
| **必填** | ✅ 必填 / ❌ 可选 |
| 类型 | `int` `long` `string` `boolean` `number` `array<T>` `object` `enum` |
| `null` | 明确允许为空的值 |
| `—` | 该字段不适用于此接口 |

**接口总数**：71 个（求职者端 46 + 管理端 25）。

---

## 1. 通用规范

### 1.1 协议与地址

| 项 | 值 |
|---|---|
| 协议 | HTTPS（生产）；HTTP（本地开发） |
| 基础路径 | `/api` |
| 请求体编码 | UTF-8 |
| 内容类型 | `application/json`（文件上传为 `multipart/form-data`） |

### 1.2 请求头

| 头 | 必填 | 说明 |
|---|:--:|---|
| `Authorization` | 除登录/注册外必填 | `Bearer <jwt>` |
| `Content-Type` | 有请求体时必填 | `application/json; charset=utf-8` |
| `X-Request-Id` | 否 | 客户端生成的追踪 ID（≤64 字符），服务端原样回传为 `traceId` |

### 1.3 响应结构

所有接口（含错误）统一返回：

```json
{
  "code": 0,
  "message": "ok",
  "data": {},
  "traceId": "9f2c1a7e"
}
```

| 字段 | 类型 | 说明 |
|---|---|---|
| `code` | int | `0` = 成功；非 0 见 §20 |
| `message` | string | 面向用户，前端可直接展示 |
| `data` | any | 业务数据；无数据为 `null` |
| `traceId` | string | 排障用；错误提示中附带 |

### 1.4 HTTP 状态码

| 状态码 | 含义 | 前端处理 |
|---|---|---|
| 200 | 业务响应（成功或业务错误，看 `code`） | 按 `code` 判断 |
| 400 | 请求体格式错误（JSON 无法解析） | 提示「请求格式错误」 |
| 401 | 未认证 / 令牌失效 | 清令牌，跳登录 |
| 403 | 已认证但无权限 | 提示无权限 |
| 404 | 路由不存在 | 提示 |
| 405 | 方法不允许 | 提示 |
| 415 | Content-Type 不支持 | 提示 |
| 429 | 触发限流 | 按 `Retry-After` 重试 |
| 500 | 服务端异常 | 提示「服务异常」+ traceId |

> **业务错误一律返回 HTTP 200**，靠 `code` 区分。仅协议层问题使用 4xx/5xx。

### 1.5 幂等性

| 方法 | 幂等 | 说明 |
|---|:--:|---|
| GET | ✅ | |
| PUT | ✅ | 重复调用结果一致 |
| DELETE | ✅ | 重复删除返回 `1004` |
| POST | ❌ | 重复提交可能产生多条记录；前端必须防抖 + 按钮 loading |

**特例**：`POST /api/applications` 在已有 `WITHDRAWN` 记录时复用原记录，等价幂等。

### 1.6 限流

| 维度 | 限制 | 超限响应 |
|---|---|---|
| 单用户 | 60 请求 / 分钟 | `429`，`Retry-After: <秒>` |
| 单用户 AI 相关 | 10 请求 / 分钟 | `429` |
| 单 IP 登录 | 20 次 / 10 分钟 | `1013` 或 `429` |

### 1.7 分页

**请求参数**

| 参数 | 类型 | 必填 | 默认 | 约束 |
|---|---|:--:|---|---|
| `page` | int | ❌ | 1 | ≥1 |
| `size` | int | ❌ | 10 | 1–100 |

**响应 `data`**

```json
{ "list": [], "total": 0, "page": 1, "size": 10 }
```

| 字段 | 类型 | 说明 |
|---|---|---|
| `list` | array | 当前页数据 |
| `total` | long | 总条数 |
| `page` | int | 当前页 |
| `size` | int | 每页条数 |

### 1.8 时间与格式

| 项 | 规范 |
|---|---|
| 日期时间 | ISO 8601，带时区：`2026-12-05T20:30:00+08:00` |
| 日期 | `YYYY-MM-DD` |
| 年月 | `YYYY-MM` |
| 时区 | 服务端一律 `Asia/Shanghai` |
| 金额 | 整数，单位「元/月」 |
| 分数 | 整数 0–100 |
| 布尔 | `true` / `false`，不用 0/1 |

### 1.9 字段命名

- 一律 lowerCamelCase
- 布尔字段用 `is` / `has` / `allow` 前缀（如 `isDefault`、`allowContactView`）
- 枚举字段值为大写常量，**前端不得翻译后回传**

### 1.10 空值

| 场景 | 返回 |
|---|---|
| 无数据的标量 | `null` |
| 无数据的数组 | `[]`（**不返回 `null`**） |
| 无数据的分页 | `{ "list": [], "total": 0, ... }` |

### 1.11 追踪与日志

- 服务端为每个请求生成 `traceId`；若客户端传了合法 `X-Request-Id`，优先使用
- 前端在错误提示中展示 `traceId`，便于排查
- 服务端日志**不记录**：密码、完整手机号、完整邮箱、简历原文、JWT

### 1.12 版本策略

- 路径不带版本号
- 只做**向后兼容**的增量（新增可选字段、新增枚举值需双端同步）
- 破坏性变更 → 新开 `/api/v2`

### 1.13 文件上传

| 项 | 规范 |
|---|---|
| Content-Type | `multipart/form-data` |
| 字段名 | `file` |
| 支持格式 | `.pdf`、`.docx` |
| 大小 | ≤ 10 MB |
| 校验 | 扩展名 + **文件头魔数**（`%PDF-` / `PK\x03\x04`） |
| 存储 | 服务端本地目录，文件名 UUID |

### 1.14 SSE

| 项 | 规范 |
|---|---|
| 方法 | `GET` |
| 认证 | `?token=<jwt>`（EventSource 无法自定义头） |
| 响应头 | `Content-Type: text/event-stream`、`Cache-Control: no-cache`、`X-Accel-Buffering: no` |
| 心跳 | 每 15 秒 `:ping` |
| 客户端超时 | 60 秒无事件则关闭 |
| 重连 | 客户端禁止自动重连 |
| 并发 | 同一 session 同时一条活跃流 |

---

## 2. 公共数据对象

### 2.1 `User`

| 字段 | 类型 | 说明 |
|---|---|---|
| `id` | long | 用户 ID |
| `username` | string | 用户名 |
| `email` | string | 邮箱（本人明文，他人打码） |
| `phone` | string\|null | 手机（本人明文，他人打码） |
| `realName` | string\|null | 姓名 |
| `role` | enum | `SEEKER` / `RECRUITER` / `ADMIN` |
| `status` | enum | `ACTIVE` / `BANNED` / `PENDING` |
| `avatarUrl` | string\|null | 本期恒为 `null`（不提供上传） |
| `createdAt` | string | 注册时间 |

### 2.2 `Page<T>`

见 §1.7。

### 2.3 `Option<T>`

用于下拉选项：

```json
{ "value": "TECH", "label": "技术面" }
```

---

## 3. 认证

### 3.1 注册

```
POST /api/auth/register
```
**权限**：公开

**请求体**

| 字段 | 类型 | 必填 | 约束 |
|---|---|:--:|---|
| `username` | string | ✅ | 4–20 位，字母/数字/下划线，唯一 |
| `email` | string | ✅ | 合法邮箱，唯一 |
| `password` | string | ✅ | 8–32 位，含字母和数字 |

```json
{ "username": "zhangsan", "email": "a@b.com", "password": "abc12345" }
```

**响应 `data`**

```json
{
  "token": "eyJhbGciOiJIUzI1NiJ9...",
  "expiresAt": "2026-12-06T20:30:00+08:00",
  "user": { "id": 2, "username": "zhangsan", "email": "a@b.com", "phone": null,
            "realName": null, "role": "SEEKER", "status": "ACTIVE",
            "avatarUrl": null, "createdAt": "2026-12-05T20:30:00+08:00" }
}
```

**错误码**

| code | 场景 |
|---|---|
| 1001 | 字段格式错误（`message` 指明字段） |
| 1010 | 用户名或邮箱已存在 |

**副作用**：自动创建 `seeker_profile` 与 `seeker_privacy` 默认记录。

---

### 3.2 登录

```
POST /api/auth/login
```
**权限**：公开

**请求体**

| 字段 | 类型 | 必填 | 说明 |
|---|---|:--:|---|
| `account` | string | ✅ | 用户名或邮箱 |
| `password` | string | ✅ | |

**响应 `data`**：同 §3.1。

**错误码**

| code | 场景 |
|---|---|
| 1012 | 账号或密码错误 |
| 1013 | 连续失败 5 次，锁定 15 分钟（`message` 含剩余分钟） |
| 1011 | 账号已被封禁 |
| 1014 | 招聘方账号待审核 |

**副作用**：登录成功清零失败计数，更新 `lastLoginAt`，写登录日志。

---

### 3.3 登出

```
POST /api/auth/logout
```
**权限**：登录用户

**响应 `data`**：`null`

> 本期 JWT 无状态，登出仅前端清除令牌；服务端记录登出日志。

---

### 3.4 当前用户

```
GET /api/auth/me
```
**权限**：登录用户

**响应 `data`**：`User`

---

## 4. 用户与隐私

### 4.1 获取档案

```
GET /api/profile
```
**权限**：`SEEKER`

**响应 `data`**

| 字段 | 类型 | 说明 |
|---|---|---|
| `targetPosition` | string\|null | 目标岗位 |
| `yearsExp` | number\|null | 工作年限，0–50，一位小数 |
| `educationLevel` | enum\|null | `专科` `本科` `硕士` `博士` |
| `city` | string\|null | 意向城市 |
| `techDirection` | string\|null | 技术方向 |
| `selfIntro` | string\|null | 自我介绍，≤500 字 |

---

### 4.2 更新档案

```
PUT /api/profile
```
**权限**：`SEEKER`

**请求体**：同 §4.1 字段，**全部可选**，只传要改的。

```json
{ "targetPosition": "Java后端开发", "yearsExp": 0.5, "city": "济南" }
```

**响应 `data`**：更新后的完整档案。

**错误码**：`1001` 字段校验失败。

---

### 4.3 获取隐私设置

```
GET /api/privacy
```
**权限**：`SEEKER`

**响应 `data`**

| 字段 | 类型 | 默认 | 说明 |
|---|---|:--:|---|
| `resumePublic` | boolean | `false` | 是否公开到人才库 |
| `allowContactView` | boolean | `false` | 是否允许在邀约被接受后展示联系方式 |

```json
{ "resumePublic": false, "allowContactView": false }
```

---

### 4.4 更新隐私设置

```
PUT /api/privacy
```
**权限**：`SEEKER`

**请求体**：任意子集。

```json
{ "resumePublic": true }
```

**响应 `data`**：更新后的完整设置。

**副作用**：关闭 `resumePublic` 后立即从人才库移除（下一次查询即不可见）。

---

### 4.5 修改密码

```
PUT /api/account/password
```
**权限**：登录用户

**请求体**

| 字段 | 类型 | 必填 | 约束 |
|---|---|:--:|---|
| `oldPassword` | string | ✅ | |
| `newPassword` | string | ✅ | 8–32 位，含字母和数字 |

**响应 `data`**：`null`

**错误码**

| code | 场景 |
|---|---|
| 1001 | 原密码错误 / 新密码不合规 |
| 1006 | 新密码与原密码相同 |

**副作用**：`token_version + 1`，所有旧令牌失效，需重新登录。

---

## 5. 简历

### 5.1 简历列表

```
GET /api/resumes
```
**权限**：`SEEKER`

**查询参数**：无（不分页，最多 10 条）

**排序**：默认简历置顶，其余 `updatedAt` 倒序。

**响应 `data`**：`Resume[]`（**数组，不分页**，最多 10 条）

```json
[ { "id": 10, "title": "Java后端-2026", "parseStatus": "SUCCESS", "isDefault": true } ]
```

**`Resume` 对象**

| 字段 | 类型 | 说明 |
|---|---|---|
| `id` | long | |
| `title` | string | 简历名称，≤50 字 |
| `fileName` | string | 原始文件名 |
| `fileType` | enum | `pdf` / `docx` |
| `fileSize` | int | 字节 |
| `parseStatus` | enum | `PENDING` `PARSING` `SUCCESS` `FAILED` |
| `parseError` | string\|null | 失败原因 |
| `isDefault` | boolean | |
| `completenessScore` | int\|null | 0–100 |
| `completenessLabel` | enum\|null | `待完善` `一般` `良好` `优秀` |
| `createdAt` | string | |
| `updatedAt` | string | |

---

### 5.2 上传简历

```
POST /api/resumes/upload
```
**权限**：`SEEKER`
**Content-Type**：`multipart/form-data`

**表单字段**

| 字段 | 类型 | 必填 | 约束 |
|---|---|:--:|---|
| `file` | file | ✅ | PDF/DOCX，≤10MB |
| `title` | string | ❌ | ≤50 字；缺省取文件名去扩展名（截断 50 字） |

**响应 `data`**：`Resume`（`parseStatus=PENDING`）

**错误码**

| code | 场景 |
|---|---|
| 1007 | 扩展名不支持 / 超过 10MB / 文件头不符 |
| 1005 | 今日解析配额已用完 |
| 1010 | 已有 10 份未删除简历 |

**副作用**：立即扣减 1 次解析配额；创建 `PARSING` 异步任务。

---

### 5.3 简历详情

```
GET /api/resumes/{id}
```
**权限**：`SEEKER`（仅本人）

**路径参数**：`id` long 简历 ID

**响应 `data`**

```json
{
  "id": 10, "title": "Java后端-2026", "fileName": "cv.pdf",
  "fileType": "pdf", "fileSize": 204800,
  "parseStatus": "SUCCESS", "parseError": null,
  "isDefault": true, "completenessScore": 78, "completenessLabel": "良好",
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
      "startDate": "2025-03", "endDate": "2025-06", "description": "...",
      "techStack": "Spring Boot,MySQL", "achievements": "...", "sortOrder": 0 }
  ],
  "skills": [ { "id": 1, "skillName": "Java", "level": "熟悉", "sortOrder": 0 } ],
  "createdAt": "...", "updatedAt": "..."
}
```

> 本人查看时 `basic.phone` / `basic.email` 为完整值。

**错误码**：`1004` 不存在或不属于当前用户。

---

### 5.4 更新简历

```
PUT /api/resumes/{id}
```
**权限**：`SEEKER`（仅本人）

**请求体**：整体替换结构化内容。

```json
{
  "title": "Java后端-2026",
  "basic": { "fullName": "张三", "phone": "13800001234", "email": "a@b.com",
             "city": "济南", "yearsExp": 0.5, "educationLevel": "本科",
             "jobIntention": "Java后端", "selfEvaluation": "..." },
  "educations": [ { "school": "...", "major": "...", "degree": "...",
                    "startDate": "2022-09", "endDate": "2026-06",
                    "description": "", "sortOrder": 0 } ],
  "experiences": [ ... ],
  "projects": [ ... ],
  "skills": [ { "skillName": "Java", "level": "熟悉", "sortOrder": 0 } ]
}
```

**子项规则**

| 情况 | 行为 |
|---|---|
| 不传 `id` | 新增 |
| 传 `id` | 更新该条 |
| 原有但未出现在数组中 | **删除** |

**响应 `data`**：同 §5.3。

**副作用**

- 重新计算 `completenessScore`
- 若原 `parseStatus=FAILED`，置为 `SUCCESS`

**错误码**

| code | 场景 |
|---|---|
| 1004 | 简历不存在 |
| 1006 | `parseStatus=PARSING`，禁止编辑 |

---

### 5.5 删除简历

```
DELETE /api/resumes/{id}
```
**权限**：`SEEKER`（仅本人）

**响应 `data`**：`null`

**副作用**

- 软删除
- 若删除的是默认简历，`updatedAt` 最新的一份自动成为默认
- 已投递记录保留，招聘方看到「该简历已被删除」占位

**错误码**

| code | 场景 |
|---|---|
| 1004 | 简历不存在 |
| 1006 | 存在 `IN_PROGRESS` 面试引用 / 简历处于 `PARSING` |

---

### 5.6 设为默认简历

```
PUT /api/resumes/{id}/default
```
**权限**：`SEEKER`（仅本人）

**响应 `data`**：`null`

**副作用**：同一用户其他简历 `isDefault` 置 false。

**错误码**：`1004` 不存在；`1006` `parseStatus ≠ SUCCESS`。

---

### 5.7 查询解析状态（轮询）

```
GET /api/resumes/{id}/status
```
**权限**：`SEEKER`（仅本人）

**响应 `data`**

```json
{ "parseStatus": "PARSING", "parseError": null, "completenessScore": null }
```

> 前端轮询间隔 2000ms，最长 120 秒。

---

### 5.8 重试解析

```
POST /api/resumes/{id}/retry-parse
```
**权限**：`SEEKER`（仅本人）

**响应 `data`**：`null`

**错误码**

| code | 场景 |
|---|---|
| 1005 | 解析配额已用完 |
| 1006 | 当前状态不是 `FAILED` |

---

## 6. 职位（求职者视角）

### 6.1 职位列表

```
GET /api/jobs
```
**权限**：`SEEKER`

**查询参数**

| 参数 | 类型 | 必填 | 说明 |
|---|---|:--:|---|
| `page` | int | ❌ | 默认 1 |
| `size` | int | ❌ | 默认 10 |
| `keyword` | string | ❌ | 匹配职位名或技能，≤50 字 |
| `city` | string | ❌ | 精确匹配 |
| `expRequired` | enum | ❌ | 见 §19 |

**排序**：`publishedAt` 倒序。

**响应 `data`**：`Page<JobBrief>`

**`JobBrief` 对象**

| 字段 | 类型 | 说明 |
|---|---|---|
| `id` | long | |
| `title` | string | 职位名 |
| `company` | object | `{ id, name, industry, scale, city }` |
| `city` | string\|null | |
| `salaryMin` | int\|null | 元/月 |
| `salaryMax` | int\|null | 元/月 |
| `expRequired` | enum\|null | |
| `educationRequired` | enum\|null | |
| `skills` | array\<string\> | 技能标签 |
| `publishedAt` | string\|null | |
| `applied` | boolean | 当前用户是否已投递（非 WITHDRAWN） |
| `applicationStatus` | enum\|null | 已投递时的状态 |

---

### 6.2 职位详情

```
GET /api/jobs/{id}
```
**权限**：`SEEKER`

**响应 `data`**：`JobBrief` + 以下字段

| 字段 | 类型 | 说明 |
|---|---|---|
| `description` | string | JD 全文 |
| `headcount` | int\|null | 招聘人数 |

**错误码**：`1004` 不存在或状态非 `ONLINE`。

---

## 7. 投递

### 7.1 投递

```
POST /api/applications
```
**权限**：`SEEKER`

**请求体**

| 字段 | 类型 | 必填 | 说明 |
|---|---|:--:|---|
| `jobId` | long | ✅ | |
| `resumeId` | long | ✅ | 必须属于本人且 `parseStatus=SUCCESS` |

**响应 `data`**

```json
{ "id": 21, "jobId": 3, "resumeId": 10, "status": "SUBMITTED",
  "matchScore": 72, "createdAt": "..." }
```

**错误码**

| code | 场景 |
|---|---|
| 1004 | 职位不存在 / 非在线 |
| 1006 | 简历不可用（非本人 / 未解析成功） |
| 1010 | 已投递（状态非 `WITHDRAWN`） |

**幂等规则**：若存在 `WITHDRAWN` 记录 → 复用，状态改回 `SUBMITTED`，不报错。

**副作用**：`job.applyCount + 1`；写通知给招聘方。

---

### 7.2 我的投递

```
GET /api/applications
```
**权限**：`SEEKER`

**查询参数**

| 参数 | 类型 | 必填 | 说明 |
|---|---|:--:|---|
| `page` / `size` | int | ❌ | |
| `status` | enum | ❌ | 按状态筛选 |

**排序**：`createdAt` 倒序。

**响应 `data`**：`Page<Application>`

**`Application` 对象**

| 字段 | 类型 | 说明 |
|---|---|---|
| `id` | long | |
| `job` | object | `{ id, title, company: { id, name } }` |
| `resumeId` | long | |
| `status` | enum | `SUBMITTED` `VIEWED` `INVITED` `REJECTED` `WITHDRAWN` |
| `matchScore` | int\|null | 投递时的规则匹配分 |
| `createdAt` | string | |
| `updatedAt` | string | |

---

### 7.3 撤回投递

```
PUT /api/applications/{id}/withdraw
```
**权限**：`SEEKER`（仅本人）

**响应 `data`**：`null`

**错误码**：`1004` 不存在；`1006` 状态不是 `SUBMITTED`/`VIEWED`。

---

## 8. 匹配分析

### 8.1 创建匹配

```
POST /api/match
```
**权限**：`SEEKER`

**请求体**

| 字段 | 类型 | 必填 | 说明 |
|---|---|:--:|---|
| `resumeId` | long | ✅ | 必须 `SUCCESS` |
| `jobId` | long | ❌ | 与 `jdText` 二选一 |
| `jdText` | string | ❌ | ≤5000 字；两者都传时以 `jdText` 为准 |

**响应 `data`**：`MatchResult`（同步，3–15 秒）

**`MatchResult` 对象**

| 字段 | 类型 | 说明 |
|---|---|---|
| `id` | long | |
| `resumeId` | long | |
| `jobId` | long\|null | |
| `totalScore` | int | 0–100，后端按权重计算 |
| `grade` | enum | `高匹配` `较匹配` `一般` `低匹配` |
| `dimensions` | object | `{ skill, experience, education, project }`，各 0–100 |
| `hits` | array\<string\> | 命中技能，≤8 |
| `gaps` | array\<string\> | 差距，≤5 |
| `suggestions` | array\<string\> | 建议，3–5 条 |
| `model` | string | `deepseek-flash` |
| `createdAt` | string | |

**错误码**：`1004`；`1006` 简历未解析成功；`1009` AI 服务异常。

---

### 8.2 查询匹配结果

```
GET /api/match/{id}
```
**权限**：`SEEKER`（仅本人）

**响应 `data`**：`MatchResult`

---

## 9. 模拟面试

### 9.1 创建面试

```
POST /api/interviews
```
**权限**：`SEEKER`

**请求体**

| 字段 | 类型 | 必填 | 约束 |
|---|---|:--:|---|
| `resumeId` | long | ✅ | `parseStatus=SUCCESS` |
| `jobId` | long | ❌ | 与 `jdText` 至少一个 |
| `jdText` | string | ❌ | ≤5000 字 |
| `interviewType` | enum | ✅ | `TECH` `HR` `MIXED` |
| `difficulty` | enum | ✅ | `JUNIOR` `MID` `SENIOR` |
| `questionCount` | int | ✅ | 5 / 8 / 10 |

**响应 `data`**：`InterviewSession`

```json
{
  "id": 1, "resumeId": 10, "jobId": 3, "jobTitle": "Java后端开发",
  "interviewType": "TECH", "difficulty": "MID", "questionCount": 5,
  "status": "IN_PROGRESS", "currentSeq": 0, "reportId": null,
  "startedAt": "2026-12-05T20:30:00+08:00", "endedAt": null
}
```

**错误码**

| code | 场景 |
|---|---|
| 1005 | 今日面试次数已用完 |
| 1006 | 简历未解析成功 / 未提供 JD |
| 1009 | 出题失败且兜底题库也失败（极少） |

**副作用**：扣减 1 次面试配额；异步生成题目计划；第 1 题立即可推送。

---

### 9.2 面试详情

```
GET /api/interviews/{id}
```
**权限**：`SEEKER`（仅本人）

**响应 `data`**：`InterviewSession`

> `reportId` 在生成后才有值。

---

### 9.3 历史消息（刷新恢复）

```
GET /api/interviews/{id}/messages
```
**权限**：`SEEKER`（仅本人）

**响应 `data`**

```json
{
  "session": { /* InterviewSession */ },
  "messages": [
    { "id": 101, "questionId": 45, "seqNo": 1, "speaker": "INTERVIEWER",
      "content": "请介绍一下你最近做的一个项目。", "isFollowUp": false,
      "createdAt": "..." },
    { "id": 102, "questionId": 45, "seqNo": 2, "speaker": "CANDIDATE",
      "content": "我最近做的是...", "isFollowUp": false, "createdAt": "..." }
  ]
}
```

**`InterviewMessage` 对象**

| 字段 | 类型 | 说明 |
|---|---|---|
| `id` | long | |
| `questionId` | long\|null | 所属题目 |
| `seqNo` | int | 全局序号，从 1 递增 |
| `speaker` | enum | `INTERVIEWER` / `CANDIDATE` |
| `content` | string | 消息内容 |
| `isFollowUp` | boolean | 是否为追问 |
| `createdAt` | string | |

---

### 9.4 提交作答

```
POST /api/interviews/{id}/answers
```
**权限**：`SEEKER`（仅本人）

**请求体**

| 字段 | 类型 | 必填 | 约束 |
|---|---|:--:|---|
| `content` | string | ✅ | 1–2000 字，去首尾空白后非空 |

**响应 `data`**

```json
{ "messageId": 102, "queued": true }
```

**错误码**：`1001` 长度不合法；`1006` 面试已结束；`1009` 判定失败（可重试流）。

**副作用**：落库作答；异步生成下一条面试官消息。

---

### 9.5 流式拉取面试官消息（SSE）

```
GET /api/interviews/{id}/stream?token=<jwt>
```
**权限**：`SEEKER`（仅本人）

**查询参数**

| 参数 | 类型 | 必填 | 说明 |
|---|---|:--:|---|
| `token` | string | ✅ | JWT |

**事件**

```
event: token
data: {"text":"你"}

event: token
data: {"text":"好"}

event: done
data: {"messageId":103,"questionId":45,"action":"FOLLOW_UP","finished":false,"currentSeq":2}

event: error
data: {"code":1009,"message":"AI 服务异常"}
```

**`done` 字段**

| 字段 | 类型 | 说明 |
|---|---|---|
| `messageId` | long | 面试官消息 ID |
| `questionId` | long | 当前题目 |
| `action` | enum | `FOLLOW_UP` / `NEXT` |
| `finished` | boolean | `true` 表示面试结束 |
| `currentSeq` | int | 当前进度 |

**错误**：若当前没有待推送消息，返回 `event: error`，`code=1006`。

---

### 9.6 提前结束

```
POST /api/interviews/{id}/finish
```
**权限**：`SEEKER`（仅本人）

**响应 `data`**

```json
{ "sessionId": 1, "status": "ABORTED", "reportId": 7 }
```

**错误码**：`1006` 已结束。

**副作用**：立即创建 `GENERATING` 报告；配额不退。

---

### 9.7 面试历史

```
GET /api/interviews
```
**权限**：`SEEKER`

**查询参数**：`page` / `size`

**排序**：`startedAt` 倒序。

**响应 `data`**：`Page<InterviewHistoryItem>`

```json
{
  "list": [
    { "id": 1, "jobTitle": "Java后端开发", "interviewType": "TECH",
      "difficulty": "MID", "questionCount": 5, "status": "COMPLETED",
      "reportId": 7, "overallScore": 76, "grade": "良好",
      "startedAt": "...", "endedAt": "..." }
  ],
  "total": 1, "page": 1, "size": 10
}
```

| 字段 | 类型 | 说明 |
|---|---|---|
| `overallScore` | int\|null | 无报告时为 `null` |
| `grade` | enum\|null | |

---

### 9.8 删除面试记录

```
DELETE /api/interviews/{id}
```
**权限**：`SEEKER`（仅本人）

**响应 `data`**：`null`

**副作用**

- 软删除
- 关联报告一并隐藏
- 该报告所有授权置为 `REVOKED`

**错误码**：`1004`；`1006` 状态为 `IN_PROGRESS`。

---

## 10. 评估报告

### 10.1 获取报告

```
GET /api/reports/{id}
```
**权限**：`SEEKER`（仅本人）

**响应 `data`**：`Report`

| 字段 | 类型 | 说明 |
|---|---|---|
| `id` | long | |
| `sessionId` | long | |
| `status` | enum | `GENERATING` `SUCCESS` `FAILED` |
| `overallScore` | int\|null | 0–100 |
| `grade` | enum\|null | `优秀` `良好` `合格` `待提升` |
| `dimensions` | object\|null | `{ professional, expression, project, match, adaptability }` |
| `summary` | string\|null | 30–80 字 |
| `improvements` | array\|null | `[{ priority: 高/中/低, content }]`，3–5 条 |
| `recommendations` | array\<string\>\|null | 2–4 条 |
| `questions` | array\|null | 逐题点评 |
| `grants` | array | 授权列表，无授权时 `[]` |
| `createdAt` | string | |

**逐题点评对象**

| 字段 | 类型 | 说明 |
|---|---|---|
| `questionId` | long | |
| `seqNo` | int | |
| `questionText` | string | |
| `score` | int | 0–100 |
| `highlights` | string\|null | 亮点，≤60 字 |
| `issues` | string\|null | 问题，≤60 字 |
| `referencePoints` | string\|null | 参考答案要点，≤100 字 |

**授权对象**

| 字段 | 类型 | 说明 |
|---|---|---|
| `companyId` | long | |
| `companyName` | string | |
| `status` | enum | `ACTIVE` / `REVOKED` |
| `grantedAt` | string | |

**错误码**：`1004` 不存在 / 所属面试已删除。

> `status=GENERATING` 时，除 `id`、`status`、`grants` 外其余为 `null`。

---

### 10.2 重试生成

```
POST /api/reports/{id}/retry
```
**权限**：`SEEKER`（仅本人）

**响应 `data`**：`null`

**错误码**：`1004`；`1006` 状态不是 `FAILED`。

---

### 10.3 可授权的企业列表

```
GET /api/companies/visible
```
**权限**：`SEEKER`

**响应 `data`**

```json
[ { "id": 1, "name": "XX科技", "industry": "互联网", "city": "济南" } ]
```

> 返回所有 `auditStatus=APPROVED` 且未删除的企业。

---

### 10.4 查询报告授权

```
GET /api/reports/{id}/grants
```
**权限**：`SEEKER`（仅本人）

**响应 `data`**：`Grant[]`（同 §10.1 授权对象）

---

### 10.5 授权报告给企业

```
POST /api/reports/{id}/grants
```
**权限**：`SEEKER`（仅本人）

**请求体**

| 字段 | 类型 | 必填 | 说明 |
|---|---|:--:|---|
| `companyIds` | array\<long\> | ✅ | 1–20 个企业 ID |

```json
{ "companyIds": [1, 2] }
```

**响应 `data`**：更新后的 `Grant[]`

**错误码**：`1001` 数组为空或超 20；`1004` 企业不存在或未通过审核。

**幂等**：已存在的授权不重复创建。

---

### 10.6 撤销授权

```
DELETE /api/reports/{id}/grants/{companyId}
```
**权限**：`SEEKER`（仅本人）

**响应 `data`**：更新后的 `Grant[]`

**副作用**：授权置为 `REVOKED`，招聘方立即不可见。

---

## 11. 邀约（求职者视角）

### 11.1 邀约列表

```
GET /api/invitations
```
**权限**：`SEEKER`

**查询参数**

| 参数 | 类型 | 必填 | 说明 |
|---|---|:--:|---|
| `page` / `size` | int | ❌ | |
| `status` | enum | ❌ | 见 §19 |

**排序**：`PENDING` 优先，其次 `createdAt` 倒序。

**响应 `data`**：`Page<Invitation>`

```json
{
  "list": [
    { "id": 9,
      "job": { "id": 3, "title": "Java后端开发" },
      "company": { "id": 1, "name": "XX科技", "city": "济南" },
      "message": "希望和你聊聊后端岗位",
      "expectedTime": "2026-12-10T14:00:00+08:00",
      "status": "PENDING",
      "expiresAt": "2026-12-12T14:00:00+08:00",
      "createdAt": "..." }
  ],
  "total": 1, "page": 1, "size": 10
}
```

---

### 11.2 接受邀约

```
PUT /api/invitations/{id}/accept
```
**权限**：`SEEKER`

**响应 `data`**：`null`

**错误码**：`1004`；`1006` 状态非 `PENDING` / 已过期。

**副作用**

- 状态置 `ACCEPTED`，写 `respondedAt`
- 若 `allowContactView=true`，招聘方此后可看到明文联系方式
- 通知招聘方

---

### 11.3 拒绝邀约

```
PUT /api/invitations/{id}/reject
```
**权限**：`SEEKER`

**请求体**

| 字段 | 类型 | 必填 | 约束 |
|---|---|:--:|---|
| `reason` | string | ❌ | ≤200 字 |

**响应 `data`**：`null`

**错误码**：`1006` 状态非 `PENDING`。

---

## 12. 通知

### 12.1 通知列表

```
GET /api/notifications
```
**权限**：登录用户

**查询参数**

| 参数 | 类型 | 必填 | 说明 |
|---|---|:--:|---|
| `page` / `size` | int | ❌ | |
| `unreadOnly` | boolean | ❌ | 默认 `false` |

**排序**：`createdAt` 倒序。

**响应 `data`**：`Page<Notification>`

| 字段 | 类型 | 说明 |
|---|---|---|
| `id` | long | |
| `type` | enum | 见 §19 |
| `title` | string | |
| `content` | string\|null | |
| `bizType` | enum\|null | `REPORT` / `INVITATION` / `APPLICATION` / `RESUME` |
| `bizId` | long\|null | 跳转用 ID |
| `isRead` | boolean | |
| `createdAt` | string | |

---

### 12.2 未读数

```
GET /api/notifications/unread-count
```
**权限**：登录用户

**响应 `data`**

```json
{ "notification": 3, "invitation": 2 }
```

---

### 12.3 标记单条已读

```
PUT /api/notifications/{id}/read
```
**权限**：登录用户（仅本人）

**响应 `data`**：`null`

---

### 12.4 全部已读

```
PUT /api/notifications/read-all
```
**权限**：登录用户

**响应 `data`**：`null`

---

## 13. 工作台

```
GET /api/dashboard
```
**权限**：`SEEKER`

**响应 `data`**

```json
{
  "hasResume": true,
  "defaultResumeId": 10,
  "quota": { "interviewUsed": 1, "interviewLimit": 2,
             "parseUsed": 2, "parseLimit": 5 },
  "recentInterviews": [
    { "id": 1, "jobTitle": "Java后端开发", "overallScore": 76, "grade": "良好",
      "status": "COMPLETED", "reportId": 7, "startedAt": "..." }
  ],
  "unreadInvitations": 2,
  "unreadNotifications": 3
}
```

| 字段 | 类型 | 说明 |
|---|---|---|
| `recentInterviews` | array | 最近 3 条 |
| `quota.*Used` | int | 今日已用 |
| `quota.*Limit` | int | 今日上限 |

---

## 14. 管理端 · 企业

> 以下接口权限均为 `RECRUITER`（除超管接口）。

### 14.1 获取企业资料

```
GET /api/admin/company
```
**响应 `data`**

| 字段 | 类型 | 说明 |
|---|---|---|
| `id` | long | |
| `name` | string | |
| `industry` | string\|null | |
| `scale` | string\|null | |
| `city` | string\|null | |
| `description` | string\|null | ≤1000 字 |
| `logoUrl` | string\|null | |
| `auditStatus` | enum | `PENDING` `APPROVED` `REJECTED` |
| `auditRemark` | string\|null | 驳回原因 |

### 14.2 更新企业资料

```
PUT /api/admin/company
```
**请求体**：`name`（必填，≤100）、`industry`、`scale`、`city`、`description`

**响应 `data`**：更新后的企业资料

**错误码**：`1006` 企业审核未通过时不允许修改（除 `name` 外的字段）

### 14.3 管理端汇总

```
GET /api/admin/dashboard
```
**响应 `data`**

```json
{
  "candidateCount": 120,
  "onlineJobCount": 4,
  "applicationCount": 56,
  "invitationCount": 18,
  "acceptedInvitationCount": 7
}
```

---

## 15. 管理端 · 职位

### 15.1 职位列表

```
GET /api/admin/jobs
```
**查询参数**：`page` `size` `status`

**响应 `data`**：`Page<AdminJob>`

| 字段 | 类型 | 说明 |
|---|---|---|
| `id` | long | |
| `title` | string | |
| `city` | string\|null | |
| `salaryMin` / `salaryMax` | int\|null | |
| `status` | enum | `DRAFT` `ONLINE` `OFFLINE` `DELETED` |
| `applyCount` | int | |
| `invitationCount` | int | |
| `viewCount` | int | |
| `publishedAt` | string\|null | |
| `updatedAt` | string | |

### 15.2 创建职位

```
POST /api/admin/jobs
```

**请求体**

| 字段 | 类型 | 必填 | 约束 |
|---|---|:--:|---|
| `title` | string | ✅ | ≤100 字 |
| `description` | string | ✅ | ≤5000 字 |
| `city` | string | ❌ | ≤50 字 |
| `salaryMin` | int | ❌ | ≥0 |
| `salaryMax` | int | ❌ | ≥`salaryMin` |
| `expRequired` | enum | ❌ | 见 §19 |
| `educationRequired` | enum | ❌ | 见 §19 |
| `headcount` | int | ❌ | 1–999 |
| `skills` | array\<string\> | ❌ | ≤15 个，每个 ≤20 字 |
| `status` | enum | ❌ | 不传默认 `ONLINE`；可传 `DRAFT` 存草稿 |

**响应 `data`**：`AdminJob`

**错误码**：`1006` 企业未通过审核；`1001` 字段校验失败。

### 15.3 职位详情（管理端）

```
GET /api/admin/jobs/{id}
```
**响应 `data`**：`AdminJob` + `description` + `skills` + `headcount`

### 15.4 更新职位

```
PUT /api/admin/jobs/{id}
```
**请求体**：同 §15.2，全部可选。

**错误码**：`1004`；`1006` 企业未通过审核。

### 15.5 上下架

```
PUT /api/admin/jobs/{id}/status
```
**请求体**

```json
{ "status": "ONLINE" }
```

**允许值**：`ONLINE` / `OFFLINE`

**错误码**：`1006` 目标状态不合法（如对 `DELETED` 操作）。

### 15.6 删除职位

```
DELETE /api/admin/jobs/{id}
```
**响应 `data`**：`null`
**副作用**：软删除，状态置 `DELETED`；已有投递记录保留。
**错误码**：`1004` 不存在。

### 15.7 该职位的投递列表

```
GET /api/admin/jobs/{id}/applications
```
**查询参数**：`page` `size` `status`

**响应 `data`**：`Page<AdminApplication>`

| 字段 | 类型 | 说明 |
|---|---|---|
| `id` | long | |
| `seekerId` | long | |
| `seekerName` | string | 打码姓名（如 `张*`） |
| `resumeId` | long | |
| `status` | enum | |
| `matchScore` | int\|null | |
| `createdAt` | string | |

---

## 16. 管理端 · 人才库

### 16.1 候选人列表

```
GET /api/admin/talent
```
**权限**：`RECRUITER`

**查询参数**

| 参数 | 类型 | 必填 | 说明 |
|---|---|:--:|---|
| `page` / `size` | int | ❌ | |
| `targetPosition` | string | ❌ | 多选用逗号分隔 |
| `yearsExpMin` / `yearsExpMax` | number | ❌ | |
| `educationLevels` | string | ❌ | 逗号分隔 |
| `skills` | string | ❌ | 逗号分隔，命中任一 |
| `matchMin` / `matchMax` | int | ❌ | 规则匹配分区间 |
| `keyword` | string | ❌ | 姓名/技能/项目关键词 |
| `onlyApplied` | boolean | ❌ | 只看投递过本企业的 |
| `jobId` | long | ❌ | 传入则计算规则匹配分，并可按匹配度排序 |
| `sort` | enum | ❌ | `match`（默认）/ `active` / `complete` |

**数据范围**：仅 `resumePublic=true` 且 `resume.parseStatus=SUCCESS` 的求职者。

**排序**：按 `sort` 参数，默认 `match`（`matchScore` 倒序）。

**响应 `data`**：`Page<CandidateSummary>`

| 字段 | 类型 | 说明 |
|---|---|---|
| `seekerId` | long | |
| `name` | string | 打码，如 `张*` |
| `targetPosition` | string\|null | |
| `yearsExp` | number\|null | |
| `educationLevel` | enum\|null | |
| `city` | string\|null | |
| `skills` | array\<string\> | 最多 10 个 |
| `completenessScore` | int | |
| `matchScore` | int\|null | 对当前选中职位的规则匹配分 |
| `lastActiveAt` | string | 最近活跃 |
| `applied` | boolean | 是否投递过本企业 |

> `matchScore` 需传 `jobId` 才计算；不传为 `null`。

---

### 16.2 候选人详情

```
GET /api/admin/talent/{seekerId}
```
**权限**：`RECRUITER`

**查询参数**：`jobId`（❌，用于规则匹配）

**响应 `data`**

```json
{
  "seekerId": 2,
  "name": "张*",
  "targetPosition": "Java后端开发",
  "yearsExp": 0.5,
  "educationLevel": "本科",
  "city": "济南",
  "phone": "138****1234",
  "email": "a***@b.com",
  "contactUnlocked": false,
  "resumePublic": true,
  "resume": {
    "basic": { ... },
    "educations": [ ... ],
    "experiences": [ ... ],
    "projects": [ ... ],
    "skills": [ ... ]
  },
  "ruleMatch": {
    "totalScore": 76,
    "dimensions": { "skill": 80, "experience": 70, "education": 100 },
    "hits": ["Java", "Spring Boot"],
    "gaps": ["缺少 K8s 经验"]
  },
  "reportSummary": {
    "reportId": 7,
    "overallScore": 76,
    "grade": "良好",
    "dimensions": { "professional": 80, "expression": 72, "project": 78, "match": 74, "adaptability": 70 }
  }
}
```

| 字段 | 类型 | 说明 |
|---|---|---|
| `contactUnlocked` | boolean | 是否已解密联系方式；`true` 时 `phone`/`email` 返回明文 |
| `reportSummary` | object\|null | **仅当存在 ACTIVE 授权时返回**；不返回逐题内容 |
| `ruleMatch` | object\|null | 未传 `jobId` 时为 `null` |

**错误码**：`1004` 不存在 / 未公开。

**副作用**：写敏感访问审计日志。

---

### 16.3 规则匹配

```
POST /api/admin/talent/{seekerId}/match
```
**权限**：`RECRUITER`

**请求体**

```json
{ "jobId": 3 }
```

**响应 `data`**

```json
{
  "totalScore": 76,
  "dimensions": { "skill": 80, "experience": 70, "education": 100 },
  "hits": ["Java", "Spring Boot", "MySQL"],
  "gaps": ["缺少 K8s 经验"]
}
```

**算法**

```
skill     = min(命中必备技能数 / 必备技能总数, 1) × 100
experience= 年限达标 100；差 1 年 60；差 2 年 30；差 3 年以上 0
education = 达到 100；低一档 50；低两档 0
total     = round(skill×0.70 + experience×0.15 + education×0.15)
```

> 管理端为**规则匹配，非 AI**，页面需标注。

**错误码**：`1004` 求职者或职位不存在。

---

## 17. 管理端 · 邀约

### 17.1 发起邀约

```
POST /api/admin/invitations
```
**权限**：`RECRUITER`

**请求体**

| 字段 | 类型 | 必填 | 约束 |
|---|---|:--:|---|
| `seekerId` | long | ✅ | 已投递本企业或已公开 |
| `jobId` | long | ✅ | 本企业 `ONLINE` 职位 |
| `message` | string | ❌ | ≤500 字 |
| `expectedTime` | string | ❌ | ISO 8601，须晚于当前时间 |

**响应 `data`**

```json
{ "id": 9, "status": "PENDING", "expiresAt": "2026-12-12T20:30:00+08:00" }
```

**错误码**

| code | 场景 |
|---|---|
| 1004 | 求职者/职位不存在 |
| 1005 | 今日邀约配额已用完（20） |
| 1006 | 职位非 `ONLINE` / 已存在 `PENDING` 邀约 |

**副作用**：写通知给求职者。

---

### 17.2 邀约列表（管理端）

```
GET /api/admin/invitations
```
**查询参数**：`page` `size` `status` `jobId`

**响应 `data`**：`Page<AdminInvitation>`

| 字段 | 类型 | 说明 |
|---|---|---|
| `id` | long | |
| `seekerId` | long | |
| `seekerName` | string | 打码 |
| `jobId` | long | |
| `jobTitle` | string | |
| `message` | string\|null | |
| `status` | enum | |
| `expectedTime` | string\|null | |
| `expiresAt` | string | |
| `createdAt` | string | |

---

### 17.3 撤销邀约

```
PUT /api/admin/invitations/{id}/cancel
```
**响应 `data`**：`null`
**错误码**：`1006` 状态非 `PENDING`。

---

## 18. 管理端 · 超管

> 以下接口权限均为 `ADMIN`。

### 18.1 用户列表

```
GET /api/admin/users
```
**查询参数**

| 参数 | 类型 | 必填 | 说明 |
|---|---|:--:|---|
| `page` / `size` | int | ❌ | |
| `role` | enum | ❌ | |
| `status` | enum | ❌ | |
| `keyword` | string | ❌ | 用户名/邮箱/企业名 |

**响应 `data`**：`Page<AdminUser>`

| 字段 | 类型 | 说明 |
|---|---|---|
| `id` | long | |
| `username` | string | |
| `email` | string | 打码 |
| `phone` | string\|null | 打码 |
| `role` | enum | |
| `status` | enum | |
| `companyName` | string\|null | 招聘方所属企业 |
| `createdAt` | string | |
| `lastLoginAt` | string\|null | |

### 18.2 封禁 / 解封

```
PUT /api/admin/users/{id}/status
```
**请求体**

```json
{ "status": "BANNED", "reason": "发布违规职位" }
```

**允许值**：`ACTIVE` / `BANNED`

**响应 `data`**：`null`

**副作用**：`token_version + 1`，立即失效；写操作审计日志。

**错误码**：`1006` 不能封禁自己 / 不能封禁其他 `ADMIN`。

### 18.3 调整角色

```
PUT /api/admin/users/{id}/role
```
**请求体**

```json
{ "role": "RECRUITER", "companyId": 1 }
```

**允许值**：`SEEKER` / `RECRUITER`

> 不允许通过此接口创建 `ADMIN`。

**错误码**：`1001` 改为 `RECRUITER` 时未传 `companyId`；`1006` 目标用户为 `ADMIN`；`1004` 企业不存在。

### 18.4 重置密码

```
POST /api/admin/users/{id}/reset-password
```
**响应 `data`**

```json
{ "tempPassword": "Xk7pQ2mN" }
```

**副作用**：写临时密码哈希；`mustChangePassword=true`；`token_version + 1`。

### 18.5 企业审核列表

```
GET /api/admin/companies
```
**查询参数**：`page` `size` `auditStatus`

**响应 `data`**：`Page<AdminCompany>`

| 字段 | 类型 | 说明 |
|---|---|---|
| `id` | long | |
| `name` | string | |
| `industry` | string\|null | |
| `city` | string\|null | |
| `auditStatus` | enum | |
| `createdAt` | string | |
| `recruiterCount` | int | 关联账号数 |

### 18.6 企业审核

```
PUT /api/admin/companies/{id}/audit
```
**请求体**

```json
{ "auditStatus": "APPROVED", "remark": "" }
```

**允许值**：`APPROVED` / `REJECTED`

**响应 `data`**：`null`

**副作用**：更新 `auditedBy` / `auditedAt`；写操作审计日志；通知招聘方。

**重复审核**：允许，以最后一次为准（同一企业可多次审核，直接覆盖结果）。

### 18.7 审计日志

```
GET /api/admin/audit/logs
```
**查询参数**

| 参数 | 类型 | 必填 | 说明 |
|---|---|:--:|---|
| `page` / `size` | int | ❌ | |
| `type` | enum | ❌ | `LOGIN` / `OPERATION` / `ACCESS` |
| `operatorId` | long | ❌ | |
| `startTime` / `endTime` | string | ❌ | ISO 8601 |

**响应 `data`**：`Page<AuditLog>`

| 字段 | 类型 | 说明 |
|---|---|---|
| `id` | long | |
| `type` | enum | |
| `operatorId` | long\|null | |
| `operatorName` | string\|null | |
| `action` | string | 如 `BAN_USER` |
| `targetType` | string\|null | |
| `targetId` | long\|null | |
| `detail` | object\|null | 变更前后值 |
| `ip` | string\|null | |
| `createdAt` | string | |

### 18.8 读取平台配置

```
GET /api/admin/config
```
**响应 `data`**

```json
[
  { "key": "quota.interview.daily", "value": "2", "description": "求职者每日模拟面试次数" },
  { "key": "quota.resume_parse.daily", "value": "5", "description": "求职者每日简历解析次数" }
]
```

### 18.9 更新平台配置

```
PUT /api/admin/config
```
**请求体**

```json
{ "items": [ { "key": "quota.interview.daily", "value": "3" } ] }
```

**响应 `data`**：更新后的配置列表

**错误码**：`1001` 非法 key / 值类型不符。

**副作用**：写操作审计日志。

---

## 19. 枚举总表

| 枚举 | 取值 |
|---|---|
| `role` | `SEEKER` `RECRUITER` `ADMIN` |
| `userStatus` | `ACTIVE` `BANNED` `PENDING` |
| `parseStatus` | `PENDING` `PARSING` `SUCCESS` `FAILED` |
| `fileType` | `pdf` `docx` |
| `interviewType` | `TECH` `HR` `MIXED` |
| `difficulty` | `JUNIOR` `MID` `SENIOR` |
| `sessionStatus` | `IN_PROGRESS` `COMPLETED` `ABORTED` |
| `questionStatus` | `ASKED` `ANSWERED` |
| `speaker` | `INTERVIEWER` `CANDIDATE` |
| `action` | `FOLLOW_UP` `NEXT` |
| `reportStatus` | `GENERATING` `SUCCESS` `FAILED` |
| `jobStatus` | `DRAFT` `ONLINE` `OFFLINE` `DELETED` |
| `applicationStatus` | `SUBMITTED` `VIEWED` `INVITED` `REJECTED` `WITHDRAWN` |
| `invitationStatus` | `PENDING` `ACCEPTED` `REJECTED` `EXPIRED` `CANCELLED` |
| `auditStatus` | `PENDING` `APPROVED` `REJECTED` |
| `notificationType` | `RESUME_PARSE_DONE` `REPORT_DONE` `INVITATION_RECEIVED` `INVITATION_ACCEPTED` `INVITATION_REJECTED` `APPLICATION_VIEWED` |
| `bizType` | `REPORT` `INVITATION` `APPLICATION` `RESUME` |
| `grade` | `优秀` `良好` `合格` `待提升` |
| `matchGrade` | `高匹配` `较匹配` `一般` `低匹配` |
| `priority` | `高` `中` `低` |
| `expRequired` | `不限` `应届` `1年以内` `1-3年` `3-5年` `5年以上` |
| `educationRequired` | `不限` `大专` `本科` `硕士` `博士` |
| `educationLevel` | `专科` `本科` `硕士` `博士` |
| `skillLevel` | `了解` `熟悉` `精通` |
| `auditLogType` | `LOGIN` `OPERATION` `ACCESS` |

---

## 20. 错误码总表

| code | HTTP | 含义 | 前端处理 |
|---|:--:|---|---|
| 0 | 200 | 成功 | — |
| 1001 | 200 | 参数错误 | 展示 `message` |
| 1002 | 401 | 未登录 / 令牌失效 | 清令牌，跳登录 |
| 1003 | 403 | 无权限 | 提示 |
| 1004 | 200 | 资源不存在 | 提示，或跳列表 |
| 1005 | 200 | 配额已用完 | 展示 `message` |
| 1006 | 200 | 当前状态不允许该操作 | 展示 `message` |
| 1007 | 200 | 文件类型或大小不合规 | 提示 |
| 1008 | 200 | 简历解析失败 | 引导手动填写 |
| 1009 | 200 | AI 服务异常 | 提供重试 |
| 1010 | 200 | 重复操作 | 提示 |
| 1011 | 200 | 账号已被封禁 | 跳登录 |
| 1012 | 200 | 账号或密码错误 | 提示 |
| 1013 | 200 | 账号已锁定 | 展示剩余时间 |
| 1014 | 200 | 招聘方账号待审核 | 提示等待 |
| 5000 | 500 | 服务端异常 | 提示 + traceId |

> `message` 一律可直接展示给用户，前端不得改写。

---

## 21. 状态机总表

### 21.1 简历 `parseStatus`

```
PENDING ──开始解析──> PARSING ──成功──> SUCCESS
                        │
                        └──失败──> FAILED ──重试──> PARSING
                                  └──手动保存──> SUCCESS
```

### 21.2 面试 `sessionStatus`

```
IN_PROGRESS ──题数用尽──> COMPLETED
            └─用户结束──> ABORTED
```

### 21.3 报告 `reportStatus`

```
GENERATING ──成功──> SUCCESS
           └─失败──> FAILED ──重试──> GENERATING
```

### 21.4 投递 `applicationStatus`

```
SUBMITTED ──招聘方查看──> VIEWED ──邀约──> INVITED
    │                       │
    └──撤回──> WITHDRAWN <──┘
任意（除 WITHDRAWN）──招聘方拒绝──> REJECTED
WITHDRAWN ──再次投递──> SUBMITTED
```

### 21.5 邀约 `invitationStatus`

```
PENDING ──接受──> ACCEPTED
        ├─拒绝──> REJECTED
        ├─到期──> EXPIRED
        └─撤销──> CANCELLED
```

### 21.6 职位 `jobStatus`

```
DRAFT ──上架──> ONLINE ──下架──> OFFLINE ──上架──> ONLINE
任意 ──删除──> DELETED（不可回退）
```

### 21.7 企业 `auditStatus`

```
PENDING ──通过──> APPROVED
        └─驳回──> REJECTED ──重新提交──> PENDING
```

### 21.8 报告授权 `grantStatus`

```
ACTIVE ──撤销──> REVOKED（永久，不恢复）
```

---

## 22. 变更记录

| 版本 | 日期 | 变更 |
|---|---|---|
| v1.0 | 2026-12-05 | 首版 |
| v1.1 | 2026-12-05 | 一致性修订：分页 size、删除边界、SSE 约定、改密失效 |
| v1.2 | 2026-12-05 | 歧义清扫：重投、PARSING 删除、grants 空数组、已删报告 1004、职位枚举 |
| v1.3 | 2026-12-05 | 开发减负：删 `SKIP`、删 `allowReportView` 总闸 |
| **v2.0** | **2026-12-05** | **企业级重写**：补齐 72 个接口的完整参数表/响应字段表/错误码/幂等/限流/状态机；新增管理端全部接口；新增 §19 枚举总表、§20 错误码总表、§21 状态机总表；新增 `1014` 错误码 |