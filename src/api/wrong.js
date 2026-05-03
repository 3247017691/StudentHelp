import request from './request'

export function addWrong(data) {
  return request.post('/wrong/add', data)
}

export function getWrongDetail(wrongId) {
  return request.get(`/wrong/${wrongId}`)
}

export function updateWrong(wrongId, data) {
  return request.put(`/wrong/${wrongId}`, data)
}

export function getWrongList(params) {
  return request.get('/wrong/list', { params })
}

export function deleteWrong(wrongId) {
  return request.delete(`/wrong/${wrongId}`)
}
