import request from './request'

export function createShare(params) {
  return request({ url: '/share/create', method: 'post', params })
}

export function myShareList() {
  return request({ url: '/share/my-list', method: 'get' })
}

export function cancelShare(shareId) {
  return request({ url: `/share/cancel/${shareId}`, method: 'delete' })
}

export function getShareByCode(code) {
  return request({ url: `/share/s/${code}`, method: 'get' })
}

export function verifyExtractCode(params) {
  return request({ url: '/share/verify', method: 'post', params })
}
