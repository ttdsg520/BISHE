import request from '../utils/request'

export function listRules() {
  return request.get('/admin/rules')
}

export function saveRule(data) {
  return request.post('/admin/rules', data)
}
