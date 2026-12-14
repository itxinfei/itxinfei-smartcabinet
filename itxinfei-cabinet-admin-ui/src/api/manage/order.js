import request from '@/utils/request'
import { toQuery, toRows, notImplemented } from './_adapter'

// 订单列表：GET /order/search
export function listOrder(query) {
  return request({
    url: '/order/search',
    method: 'get',
    params: toQuery(query)
  }).then(res => toRows(res))
}

// 订单详情：后端未提供 GET /order/{id}，只能通过 /order/search 条件检索
export function getOrder(id) {
  return notImplemented('订单详情')
}

// 新增订单：订单由设备端下单产生，后台不应新增
export function addOrder(data) {
  return notImplemented('订单新增')
}

// 修改订单：后端未提供 PUT /order
export function updateOrder(data) {
  return notImplemented('订单修改')
}

// 删除订单：后端未提供 DELETE /order
export function delOrder(id) {
  return notImplemented('订单删除')
}
