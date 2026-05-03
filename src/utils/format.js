export const STATUS = Object.freeze({
  NOT_STARTED: 0,
  IN_PROGRESS: 1,
  COMPLETED: 2
})

const STATUS_LABELS = {
  [STATUS.NOT_STARTED]: '未开始',
  [STATUS.IN_PROGRESS]: '进行中',
  [STATUS.COMPLETED]: '已完成'
}

export const statusText = (status) => STATUS_LABELS[status] ?? '未知'

export const formatProgress = (plan) => {
  const target = plan?.targetMinutes || 0
  const completed = plan?.completedMinutes || 0
  if (!target) return 0
  return Math.min(100, Math.round((completed / target) * 100))
}