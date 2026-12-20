export const ROLE = {
  SEEKER: { label: '求职者', type: 'info' },
  RECRUITER: { label: '招聘方', type: 'primary' },
  ADMIN: { label: '平台超管', type: 'danger' },
}

export const USER_STATUS = {
  ACTIVE: { label: '正常', type: 'success' },
  BANNED: { label: '已封禁', type: 'danger' },
  PENDING: { label: '审核中', type: 'warning' },
}

export const AUDIT_STATUS = {
  PENDING: { label: '待审核', type: 'warning' },
  APPROVED: { label: '已通过', type: 'success' },
  REJECTED: { label: '已驳回', type: 'danger' },
}

export const JOB_STATUS = {
  DRAFT: { label: '草稿', type: 'info' },
  ONLINE: { label: '在招', type: 'success' },
  OFFLINE: { label: '已下架', type: 'warning' },
  DELETED: { label: '已删除', type: 'info' },
}

export const APPLICATION_STATUS = {
  SUBMITTED: { label: '已投递', type: 'info' },
  VIEWED: { label: '已查看', type: 'primary' },
  INVITED: { label: '已邀约', type: 'success' },
  REJECTED: { label: '已拒绝', type: 'danger' },
  WITHDRAWN: { label: '已撤回', type: 'info' },
}

export const INVITATION_STATUS = {
  PENDING: { label: '待回应', type: 'warning' },
  ACCEPTED: { label: '已接受', type: 'success' },
  REJECTED: { label: '已拒绝', type: 'danger' },
  EXPIRED: { label: '已过期', type: 'info' },
  CANCELLED: { label: '已撤销', type: 'info' },
}

export const AUDIT_LOG_TYPE = {
  LOGIN: { label: '登录日志', type: 'info' },
  OPERATION: { label: '操作日志', type: 'primary' },
  ACCESS: { label: '敏感访问', type: 'warning' },
}

export const GRADE = {
  优秀: { label: '优秀', type: 'success' },
  良好: { label: '良好', type: 'primary' },
  合格: { label: '合格', type: 'warning' },
  待提升: { label: '待提升', type: 'danger' },
}

export const EXP_REQUIRED = ['不限', '应届', '1年以内', '1-3年', '3-5年', '5年以上']
export const EDUCATION_REQUIRED = ['不限', '专科', '本科', '硕士', '博士']
export const EDUCATION_LEVELS = ['专科', '本科', '硕士', '博士']
export const JOB_STATUSES = ['DRAFT', 'ONLINE', 'OFFLINE']
export const USER_ROLES = ['SEEKER', 'RECRUITER']
export const USER_STATUSES = ['ACTIVE', 'BANNED']
export const AUDIT_STATUSES = ['PENDING', 'APPROVED', 'REJECTED']
export const AUDIT_TYPES = ['LOGIN', 'OPERATION', 'ACCESS']

export function enumLabel(map, value) {
  if (value == null || value === '') return '—'
  return map?.[value]?.label ?? value
}

export function enumType(map, value) {
  return map?.[value]?.type ?? 'info'
}