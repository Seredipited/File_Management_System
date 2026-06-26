import request from './request'

export function listUsers(params) {
  return request({ url: '/admin/users', method: 'get', params })
}

export function allocateSpace(userId, params) {
  return request({ url: `/admin/users/${userId}/space`, method: 'put', params })
}

export function toggleUserStatus(userId, params) {
  return request({ url: `/admin/users/${userId}/status`, method: 'put', params })
}

export function deleteUser(userId) {
  return request({ url: `/admin/users/${userId}`, method: 'delete' })
}

export function listAllFiles(params) {
  return request({ url: '/admin/files', method: 'get', params })
}

export function adminDeleteFile(fileId) {
  return request({ url: `/admin/files/${fileId}`, method: 'delete' })
}

export function getStats() {
  return request({ url: '/admin/stats', method: 'get' })
}
