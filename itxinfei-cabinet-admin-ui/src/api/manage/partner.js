import request from '@/utils/request'
import { toQuery, toRows, notImplemented } from './_adapter'

// 合作商列表：GET /partner/search
export function listPartner(query) {
  return request({
    url: '/partner/search',
    method: 'get',
    params: toQuery(query)
  }).then(res => toRows(res))
}

// 合作商详情：GET /partner/{id}
export function getPartner(id) {
  return request({
    url: '/partner/' + id,
    method: 'get'
  })
}

// 新增合作商：后端未提供 POST /partner
export function addPartner(data) {
  return notImplemented('合作商新增')
}

// 修改合作商：PUT /partner/{id}
export function updatePartner(data) {
  return request({
    url: '/partner/' + data.id,
    method: 'put',
    data: data
  })
}

// 删除合作商：DELETE /partner/{id}
export function delPartner(id) {
  return request({
    url: '/partner/' + id,
    method: 'delete'
  })
}

// 重置合作商密码：PUT /partner/resetPwd/{id}
export function resetPartnerPwd(id) {
  return request({
    url: '/partner/resetPwd/' + id,
    method: 'put'
  })
}
