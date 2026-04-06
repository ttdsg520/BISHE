import request from '../utils/request'

export function fetchPage(params) {
  return request.get('/germplasm/page', { params })
}

export function getById(id) {
  return request.get(`/germplasm/${id}`)
}

export function create(data) {
  return request.post('/germplasm', data)
}

export function update(id, data) {
  return request.put(`/germplasm/${id}`, data)
}

export function remove(id) {
  return request.delete(`/germplasm/${id}`)
}

export function importExcel(file) {
  const fd = new FormData()
  fd.append('file', file)
  return request.post('/germplasm/import', fd, {
    headers: { 'Content-Type': 'multipart/form-data' }
  })
}

export function fetchTraits(germplasmId) {
  return request.get(`/germplasm/${germplasmId}/traits`)
}

export function saveTrait(germplasmId, data) {
  return request.post(`/germplasm/${germplasmId}/traits`, data)
}

export function deleteTrait(germplasmId, id) {
  return request.delete(`/germplasm/${germplasmId}/traits/${id}`)
}

export function fetchCurve(germplasmId, params) {
  return request.get(`/germplasm/${germplasmId}/traits/curve`, { params })
}

export function fetchPedigreeTree(id) {
  return request.get(`/germplasm/${id}/pedigree/tree`)
}

export function fetchAncestors(id) {
  return request.get(`/germplasm/${id}/pedigree/ancestors`)
}
