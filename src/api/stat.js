import request from './request'

export function getDailyStat() {
  return request.get('/stat/daily')
}

export function getSubjectStat() {
  return request.get('/stat/subject')
}
