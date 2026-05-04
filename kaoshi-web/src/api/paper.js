import request from '@/utils/request'

export function getPaperList(params) {
  return request.get('/paper/list', { params })
}

export function getPublishedPapers() {
  return request.get('/paper/published')
}

export function getPaper(id) {
  return request.get(`/paper/${id}`)
}

export function addPaper(data) {
  return request.post('/paper', data)
}

export function updatePaper(data) {
  return request.put('/paper', data)
}

export function deletePaper(id) {
  return request.delete(`/paper/${id}`)
}

export function publishPaper(id) {
  return request.put(`/paper/publish/${id}`)
}

export function unpublishPaper(id) {
  return request.put(`/paper/unpublish/${id}`)
}
