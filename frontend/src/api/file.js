import request, { chunkRequest } from './request'

// 检查文件MD5
export function checkFile(params) {
  return request({ url: '/file/check', method: 'get', params })
}

// 分片上传（使用专用实例：更长超时 + 不弹全局错误）
export function chunkUpload(formData) {
  return chunkRequest({
    url: '/file/chunk-upload',
    method: 'post',
    data: formData
  })
}

// 合并分片
export function mergeChunks(params) {
  return request({ url: '/file/merge-chunks', method: 'post', params })
}

// 秒传
export function instantUpload(params) {
  return request({ url: '/file/instant-upload', method: 'post', params })
}

// 创建文件夹
export function createFolder(params) {
  return request({ url: '/file/folder/create', method: 'post', params })
}

// 文件列表
export function listFiles(params) {
  return request({ url: '/file/list', method: 'get', params })
}

// 文件夹树（移动文件时使用）
export function getFolderTree() {
  return request({ url: '/file/folder-tree', method: 'get' })
}

// 重命名
export function renameFile(fileId, params) {
  return request({ url: `/file/rename/${fileId}`, method: 'put', params })
}

// 移动文件
export function moveFile(fileId, params) {
  return request({ url: `/file/move/${fileId}`, method: 'put', params })
}

// 删除到回收站
export function deleteFile(fileId) {
  return request({ url: `/file/delete/${fileId}`, method: 'delete' })
}

// 回收站列表
export function recycleList() {
  return request({ url: '/file/recycle/list', method: 'get' })
}

// 还原文件
export function restoreFile(fileId) {
  return request({ url: `/file/recycle/restore/${fileId}`, method: 'put' })
}

// 彻底删除
export function permanentDelete(fileId) {
  return request({ url: `/file/recycle/permanent/${fileId}`, method: 'delete' })
}

// 预览
export function previewFile(fileId) {
  return request({ url: `/file/preview/${fileId}`, method: 'get' })
}

// 文件流（通过后端代理访问，用于 Office/PDF 在线预览）
export function getStreamUrl(fileId) {
  // 直接返回完整 URL，供 iframe 使用
  return `/api/file/stream/${fileId}`
}

// 下载
export function downloadFile(fileId) {
  return request({ url: `/file/download/${fileId}`, method: 'get' })
}
