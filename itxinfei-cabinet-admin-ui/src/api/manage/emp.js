import request from '@/utils/request'
import { toQuery, toRows } from './_adapter'

// 员工列表：GET /user/search
export function listEmp(query) {
  return request({
    url: '/user/search',
    method: 'get',
    params: toQuery(query)
  }).then(res => toRows(res))
}

// 员工详情：GET /user/{id}
export function getEmp(id) {
  return request({
    url: '/user/' + id,
    method: 'get'
  })
}

// 新增员工：POST /user
export function addEmp(data) {
  return request({
    url: '/user',
    method: 'post',
    data: data
  })
}

// 修改员工：PUT /user/{id}
export function updateEmp(data) {
  return request({
    url: '/user/' + data.id,
    method: 'put',
    data: data
  })
}

// 删除员工：DELETE /user/{id}
export function delEmp(id) {
  return request({
    url: '/user/' + id,
    method: 'delete'
  })
}
