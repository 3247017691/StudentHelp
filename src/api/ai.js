import { longTimeoutService } from './request'

export function analyzeLearning(data) {
  return longTimeoutService.post('/ai/analyze', data)
}
