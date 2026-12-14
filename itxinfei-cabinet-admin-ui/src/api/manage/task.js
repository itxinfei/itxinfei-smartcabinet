import request from '@/utils/request'
import { toQuery, toRows } from './_adapter'

// 工单列表：GET /task/search
export function listTask(query) {
  return request({
    url: '/task/search',
    method: 'get',
    params: toQuery(query)
  }).then(res => toRows(res))
}

// 工单详情：GET /task/taskInfo/{taskId}
export function getTask(taskId) {
  return request({
    url: '/task/taskInfo/' + taskId,
    method: 'get'
  })
}

// 创建工单：POST /task/create
export function addTask(data) {
  return request({
    url: '/task/create',
    method: 'post',
    data: data
  })
}

// 修改工单：PUT /task/{taskId}
export function updateTask(data) {
  return request({
    url: '/task/' + data.taskId,
    method: 'put',
    data: data
  })
}

// 取消工单：后端用 POST /task/cancel/{taskId}（不是 DELETE）
export function delTask(taskId) {
  return request({
    url: '/task/cancel/' + taskId,
    method: 'post'
  })
}

// 按售货机取维修员列表：GET /user/repairerList/{innerCode}
export function getOperationList(innerCode) {
  return request({
    url: '/user/repairerList/' + innerCode,
    method: 'get'
  })
}

// 按售货机取运营员列表：GET /user/operatorList/{innerCode}
export function getBusinessList(innerCode) {
  return request({
    url: '/user/operatorList/' + innerCode,
    method: 'get'
  })
}

// 工单明细（补货清单）：GET /task/details/{taskId}
export function getTaskDetails(taskId) {
  return request({
    url: '/task/details/' + taskId,
    method: 'get'
  })
}

// 获取补货预警阈值：GET /task/supplyAlertValue
export function getJob(id) {
  return request({
    url: '/task/supplyAlertValue',
    method: 'get'
  })
}

// 设置补货自动配置：POST /task/autoSupplyConfig
export function setJob(data) {
  return request({
    url: '/task/autoSupplyConfig',
    method: 'post',
    data: data
  })
}
