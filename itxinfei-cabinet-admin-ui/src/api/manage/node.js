import request from '@/utils/request'
import { toQuery, toRows, notImplemented } from './_adapter'

// 点位列表：GET /node/search
export function listNode(query) {
  return request({
    url: '/node/search',
    method: 'get',
    params: toQuery(query)
  }).then(res => toRows(res))
}

// 点位详情：GET /node/{id}
export function getNode(id) {
  return request({
    url: '/node/' + id,
    method: 'get'
  })
}

// 新增点位：后端未提供 POST /node
export function addNode(data) {
  return notImplemented('点位新增')
}

// 修改点位：PUT /node/{id}
export function updateNode(data) {
  return request({
    url: '/node/' + data.id,
    method: 'put',
    data: data
  })
}

// 删除点位：DELETE /node/{id}
export function delNode(id) {
  return request({
    url: '/node/' + id,
    method: 'delete'
  })
}
