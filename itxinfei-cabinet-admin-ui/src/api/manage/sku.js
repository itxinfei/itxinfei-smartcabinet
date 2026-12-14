import request from '@/utils/request'
import { toQuery, toRows, notImplemented } from './_adapter'

// 商品列表：GET /sku/search
export function listSku(query) {
  return request({
    url: '/sku/search',
    method: 'get',
    params: toQuery(query)
  }).then(res => toRows(res))
}

// 商品详情：GET /sku/{skuId}
export function getSku(skuId) {
  return request({
    url: '/sku/' + skuId,
    method: 'get'
  })
}

// 新增商品：POST /sku（后端唯一提供新增的资源）
export function addSku(data) {
  return request({
    url: '/sku',
    method: 'post',
    data: data
  })
}

// 修改商品：PUT /sku/{skuId}
export function updateSku(data) {
  return request({
    url: '/sku/' + data.skuId,
    method: 'put',
    data: data
  })
}

// 删除商品：后端未提供 DELETE /sku
export function delSku(skuId) {
  return notImplemented('商品删除')
}
