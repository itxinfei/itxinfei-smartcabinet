import request from '@/utils/request'
import { toQuery, toRows, notImplemented } from './_adapter'

// 区域列表：GET /region/search
export function listRegion(query) {
  return request({
    url: '/region/search',
    method: 'get',
    params: toQuery(query)
  }).then(res => toRows(res))
}

// 区域详情：GET /region/{regionId}
export function getRegion(id) {
  return request({
    url: '/region/' + id,
    method: 'get'
  })
}

// 新增区域：后端未提供 POST /region
export function addRegion(data) {
  return notImplemented('区域新增')
}

// 修改区域：PUT /region/{id}
export function updateRegion(data) {
  return request({
    url: '/region/' + data.id,
    method: 'put',
    data: data
  })
}

// 删除区域：DELETE /region/{regionId}
export function delRegion(id) {
  return request({
    url: '/region/' + id,
    method: 'delete'
  })
}
