import request from '../utils/request'

export function recommend(germplasmId, topN = 5) {
  return request.get(`/recommend/${germplasmId}`, { params: { topN } })
}
