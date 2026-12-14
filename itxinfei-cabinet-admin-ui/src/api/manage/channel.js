import request from '@/utils/request'

// 货道列表：GET /channel/channelList/{innerCode}
export function getGoodsList(innerCode) {
  return request({
    url: '/channel/channelList/' + innerCode,
    method: 'get'
  })
}

// 设备类型详情（用于取货道数量等）：GET /vmType/{typeId}
export function getGoodsType(typeId) {
  return request({
    url: '/vmType/' + typeId,
    method: 'get'
  })
}

// 提交货道配置：PUT /channel/channelConfig
export function channelConfig(data) {
  return request({
    url: '/channel/channelConfig',
    method: 'put',
    data: data
  })
}
