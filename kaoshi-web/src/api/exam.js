import request from '@/utils/request'

export function getMyExamList(params) {
  return request.get('/exam/paper/list', { params })
}

export function getExamResultList(params) {
  return request.get('/exam/result/list', { params })
}

export function getExamRecord(id) {
  return request.get(`/exam/${id}`)
}

export function startExam(paperId) {
  return request.post(`/exam/start/${paperId}`)
}

export function submitExam(data) {
  return request.post('/exam/submit', data)
}

export function markExam(data) {
  return request.post('/exam/mark', data)
}

export function getMyRecords() {
  return request.get('/exam/my')
}
