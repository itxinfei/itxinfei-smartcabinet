import request from '@/utils/request'
import { toQuery, toRows, notImplemented } from './_adapter'

// 设备类型列表：GET /vmType/search
export function listVmType(query) {
  return request({
    url: '/vmType/search',
    method: 'get',
    params: toQuery(query)
  }).then(res => toRows(res))
}

// 设备类型详情：GET /vmType/{typeId}
export function getVmType(id) {
  return request({
    url: '/vmType/' + id,
    method: 'get'
  })
}

// 新增设备类型：后端未提供 POST /vmType
export function addVmType(data) {
  return notImplemented('设备类型新增')
}

// 修改设备类型：PUT /vmType/{typeId}
export function updateVmType(data) {
  return request({
    url: '/vmType/' + data.typeId,
    method: 'put',
    data: data
  })
}

// 删除设备类型：DELETE /vmType/{typeId}
export function delVmType(id) {
  return request({
    url: '/vmType/' + id,
    method: 'delete'
  })
}
