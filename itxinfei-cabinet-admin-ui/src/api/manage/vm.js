import request from '@/utils/request'
import { toQuery, toRows, notImplemented } from './_adapter'

// 设备列表：GET /vm/search（pageIndex / pageSize / status / innerCode）
export function listVm(query) {
  return request({
    url: '/vm/search',
    method: 'get',
    params: toQuery(query)
  }).then(res => toRows(res))
}

// 设备详情：GET /vm/{id}
export function getVm(id) {
  return request({
    url: '/vm/' + id,
    method: 'get'
  })
}

// 新增设备：后端未提供 POST /vm（设备由投放工单创建）
export function addVm(data) {
  return notImplemented('设备新增')
}

// 修改设备（投放/迁移点位）：PUT /vm/{id}/{nodeId}
export function updateVm(data) {
  return request({
    url: '/vm/' + data.id + '/' + data.nodeId,
    method: 'put',
    data: data
  })
}

// 删除设备：后端未提供 DELETE /vm
export function delVm(id) {
  return notImplemented('设备删除')
}
