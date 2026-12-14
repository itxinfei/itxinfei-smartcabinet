import request from '@/utils/request'
import { notImplemented } from './_adapter'

// 工单类型列表：GET /taskType/list（后端返回全量 List）
export function listTaskType(query) {
  return request({
    url: '/taskType/list',
    method: 'get'
  }).then(list => {
    const rows = Array.isArray(list) ? list : []
    return { rows: rows, total: rows.length }
  })
}

// 工单类型详情：GET /taskType/{typeId}
export function getTaskType(typeId) {
  return request({
    url: '/taskType/' + typeId,
    method: 'get'
  })
}

// 新增工单类型：后端未提供 POST /taskType
export function addTaskType(data) {
  return notImplemented('工单类型新增')
}

// 修改工单类型：PUT /taskType/{typeId}
export function updateTaskType(data) {
  return request({
    url: '/taskType/' + data.typeId,
    method: 'put',
    data: data
  })
}

// 删除工单类型：DELETE /taskType/{typeId}
export function delTaskType(typeId) {
  return request({
    url: '/taskType/' + typeId,
    method: 'delete'
  })
}

// 取消工单：POST /task/cancel/{taskId}
export function cancelTaskType(data) {
  const taskId = (data && (data.taskId || data.id)) || ''
  return request({
    url: '/task/cancel/' + taskId,
    method: 'post'
  })
}
