import request from '@/utils/request'
import { notImplemented } from './_adapter'

// 商品分类：GET /skuClass/all（后端返回全量列表，同时供分类下拉使用）
export function listSkuClass(query) {
  return request({
    url: '/skuClass/all',
    method: 'get'
  }).then(list => {
    const rows = Array.isArray(list) ? list : []
    return { rows: rows, total: rows.length }
  })
}

// 商品分类详情：GET /skuClass/{classId}
export function getSkuClass(classId) {
  return request({
    url: '/skuClass/' + classId,
    method: 'get'
  })
}

// 新增商品分类：后端未提供 POST /skuClass
export function addSkuClass(data) {
  return notImplemented('商品分类新增')
}

// 修改商品分类：PUT /skuClass/{classId}
export function updateSkuClass(data) {
  return request({
    url: '/skuClass/' + data.classId,
    method: 'put',
    data: data
  })
}

// 删除商品分类：后端未提供 DELETE /skuClass
export function delSkuClass(classId) {
  return notImplemented('商品分类删除')
}
