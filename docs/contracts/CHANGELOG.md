# 契约变更记录

| 版本 | 日期 | 变更 | 影响方 | 作者 |
|---|---|---|---|---|
| v1.0 | 2026-12-05 | 首版冻结：认证、档案隐私、简历、职位、投递、匹配、面试（含 SSE）、报告、邀约、通知、工作台 | A / B | Agent A |
| v1.1 | 2026-12-05 | 一致性修订：①简历列表分页示例 size 20→10；②删除简历新增 `1006`（有进行中面试）；③删除面试明确副作用（报告隐藏、授权置 REVOKED）；④SSE 增加响应头、心跳、超时、并发、重连约定；⑤改密后旧 token 失效 | A / B | Agent A |
| v1.2 | 2026-12-05 | 歧义清扫：①投递支持 `WITHDRAWN` 后重投（复用原记录）；②删除简历在 `PARSING` 时也返回 `1006`；③报告 `grants` 无授权时返回 `[]`；④报告所属面试已删除时返回 `1004`；⑤补充 `expRequired`/`educationRequired` 枚举 | A / B | Agent A |
| v1.3 | 2026-12-05 | 开发减负：①SSE `done.action` 删除 `SKIP`，只剩 `FOLLOW_UP` / `NEXT`；②`/api/privacy` 删除 `allowReportView` 字段，报告可见仅由 `report_grant` 决定；③`/api/reports/{id}/grants` 不再有 `1006` 总闸错误 | A / B | Agent A |

---

## 变更模板

```
## v1.x · YYYY-MM-DD
- 变更内容：
- 原因：
- 影响接口：
- 需同步方：A / B
- 用户确认：是/否
```