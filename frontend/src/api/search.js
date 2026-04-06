import request from '../utils/request'

export function suggest(keyword, limit = 8) {
  return request.get('/search/suggest', { params: { keyword, limit } })
}
