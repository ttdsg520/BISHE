import request from '../utils/request'

export function listTags() {
  return request.get('/tags/list')
}

export function createTag(data) {
  return request.post('/tags', data)
}

export function deleteTag(id) {
  return request.delete(`/tags/${id}`)
}

export function getGermplasmTags(id) {
  return request.get(`/germplasm/${id}/tags`)
}

export function bindTags(id, tagIds) {
  return request.post(`/germplasm/${id}/tags`, { tagIds })
}
