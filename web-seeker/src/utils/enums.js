export const PARSE_STATUS = {
  PENDING: { label: '排队中', type: 'info' },
  PARSING: { label: '解析中', type: 'warning' },
  SUCCESS: { label: '已解析', type: 'success' },
  FAILED: { label: '解析失败', type: 'danger' },
}

export const SESSION_STATUS = {
  IN_PROGRESS: { label: '进行中', type: 'primary' },
  COMPLETED: { label: '已完成', type: 'success' },
  ABORTED: { label: '已中止', type: 'info' },
}

export const INTERVIEW_TYPE = {
  TECH: { label: '技术面', type: 'primary' },
  HR: { label: 'HR 面', type: 'primary' },
  MIXED: { label: '综合面', type: 'primary' },
}

export const DIFFICULTY = {
  JUNIOR: { label: '初级', type: 'info' },
  MID: { label: '中级', type: 'warning' },
  SENIOR: { label: '高级', type: 'danger' },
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

export const REPORT_STATUS = {
  GENERATING: { label: '生成中', type: 'warning' },
  SUCCESS: { label: '已生成', type: 'success' },
  FAILED: { label: '生成失败', type: 'danger' },
}

export const GRADE = {
  优秀: { label: '优秀', type: 'success' },
  良好: { label: '良好', type: 'primary' },
  合格: { label: '合格', type: 'warning' },
  待提升: { label: '待提升', type: 'danger' },
}

export const MATCH_GRADE = {
  高匹配: { label: '高匹配', type: 'success' },
  较匹配: { label: '较匹配', type: 'primary' },
  一般: { label: '一般', type: 'warning' },
  低匹配: { label: '低匹配', type: 'danger' },
}

export const EDUCATION_LEVELS = ['专科', '本科', '硕士', '博士']
export const EXP_REQUIRED = ['不限', '应届', '1年以内', '1-3年', '3-5年', '5年以上']
export const SKILL_LEVELS = ['了解', '熟悉', '精通']
export const INTERVIEW_TYPES = ['TECH', 'HR', 'MIXED']
export const DIFFICULTIES = ['JUNIOR', 'MID', 'SENIOR']
export const QUESTION_COUNTS = [5, 8, 10]

export function enumLabel(map, value) {
  if (value == null || value === '') return '—'
  return map?.[value]?.label ?? value
}

export function enumType(map, value) {
  return map?.[value]?.type ?? 'info'
}