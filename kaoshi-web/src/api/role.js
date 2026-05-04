import request from '@/utils/request'

export function getRoleList(params) {
  return request.get('/role/list', { params })
}

export function getAllRoles() {
  return request.get('/role/all')
}

export function getRole(id) {
  return request.get(`/role/${id}`)
}

export function addRole(data) {
  return request.post('/role', data)
}

export function updateRole(data) {
  return request.put('/role', data)
}

export function deleteRole(id) {
  return request.delete(`/role/${id}`)
}

export function getRoleMenuIds(roleId) {
  return request.get(`/role/menuIds/${roleId}`)
}

export function assignPermissions(data) {
  return request.put('/role/assignPermissions', data)
}
