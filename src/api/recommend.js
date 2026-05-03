import request from './request'

export function getRecommendList(params) {
  return request.get('/recommend', { params })
}
