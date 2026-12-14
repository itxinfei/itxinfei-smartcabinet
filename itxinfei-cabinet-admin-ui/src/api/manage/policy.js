import request from '@/utils/request'
import { toQuery, toRows, notImplemented } from './_adapter'

// 策略列表：GET /policy/search
export function listPolicy(query) {
  return request({
    url: '/policy/search',
    method: 'get',
    params: toQuery(query)
  }).then(res => toRows(res))
}

// 策略详情：GET /policy/{policyId}
export function getPolicy(policyId) {
  return request({
    url: '/policy/' + policyId,
    method: 'get'
  })
}

// 新增策略：后端未提供 POST /policy
export function addPolicy(data) {
  return notImplemented('策略新增')
}

// 修改策略：PUT /policy/{policyId}
export function updatePolicy(data) {
  return request({
    url: '/policy/' + data.policyId,
    method: 'put',
    data: data
  })
}

// 删除策略：DELETE /policy/{policyId}
export function delPolicy(policyId) {
  return request({
    url: '/policy/' + policyId,
    method: 'delete'
  })
}
