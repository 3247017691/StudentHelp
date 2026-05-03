import request from './request'

export function addPlan(data) {
  return request.post('/plan/add', data)
}

export function getPlanList(params) {
  return request.get('/plan/list', { params })
}

export function updatePlan(planId, data) {
  return request.put(`/plan/${planId}`, data)
}

export function deletePlan(planId) {
  return request.delete(`/plan/${planId}`)
}

export function checkPlan(planId, data) {
  return request.put(`/plan/check/${planId}`, data)
}
