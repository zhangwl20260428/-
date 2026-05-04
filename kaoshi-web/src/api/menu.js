import request from '@/utils/request'

export function getMenus() {
  return request.get('/menu/user')
}

export function getMenuList() {
  return request.get('/menu/list')
}

export function getMenuTree() {
  return request.get('/menu/tree')
}

export function getMenu(id) {
  return request.get(`/menu/${id}`)
}

export function addMenu(data) {
  return request.post('/menu', data)
}

export function updateMenu(data) {
  return request.put('/menu', data)
}

export function deleteMenu(id) {
  return request.delete(`/menu/${id}`)
}
