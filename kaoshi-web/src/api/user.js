import request from '@/utils/request'

export function getUserList(params) {
  return request.get('/user/list', { params })
}

export function getUser(id) {
  return request.get(`/user/${id}`)
}

export function addUser(data) {
  return request.post('/user', data)
}

export function updateUser(data) {
  return request.put('/user', data)
}

export function deleteUser(id) {
  return request.delete(`/user/${id}`)
}

export function resetPwd(data) {
  return request.put('/user/resetPwd', data)
}

export function assignRoles(data) {
  return request.put('/user/assignRoles', data)
}
