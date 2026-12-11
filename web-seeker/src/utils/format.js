import dayjs from 'dayjs'
import relativeTime from 'dayjs/plugin/relativeTime'
import 'dayjs/locale/zh-cn'

dayjs.extend(relativeTime)
dayjs.locale('zh-cn')

export function formatDateTime(value) {
  return value ? dayjs(value).format('YYYY-MM-DD HH:mm') : '—'
}

export function formatDate(value) {
  return value ? dayjs(value).format('YYYY-MM-DD') : '—'
}

export function fromNow(value) {
  if (!value) return '—'
  const time = dayjs(value)
  if (!time.isValid()) return '—'
  if (Math.abs(dayjs().diff(time, 'hour')) < 24) {
    return time.fromNow()
  }
  return time.format('YYYY-MM-DD HH:mm')
}

export function formatSalary(min, max) {
  const toK = (value) => Math.round(value / 1000)
  if (min == null && max == null) return '—'
  if (min != null && max != null) return `${toK(min)}-${toK(max)}K`
  return `${toK(min ?? max)}K`
}

export function formatFileSize(bytes) {
  if (bytes == null) return '—'
  if (bytes < 1024) return `${bytes} B`
  if (bytes < 1024 * 1024) return `${(bytes / 1024).toFixed(1)} KB`
  return `${(bytes / 1024 / 1024).toFixed(1)} MB`
}

export function display(value) {
  return value === null || value === undefined || value === '' ? '—' : value
}

export function remainingTime(value) {
  if (!value) return '—'
  const target = dayjs(value)
  if (!target.isValid()) return '—'
  const diff = target.diff(dayjs())
  if (diff <= 0) return '已过期'
  const days = Math.floor(diff / 86400000)
  const hours = Math.floor((diff % 86400000) / 3600000)
  if (days > 0) return `${days} 天 ${hours} 小时`
  const minutes = Math.max(1, Math.floor((diff % 3600000) / 60000))
  return `${hours} 小时 ${minutes} 分钟`
}

export function completenessLabel(score) {
  if (score == null) return null
  if (score >= 90) return '优秀'
  if (score >= 70) return '良好'
  if (score >= 40) return '一般'
  return '待完善'
}