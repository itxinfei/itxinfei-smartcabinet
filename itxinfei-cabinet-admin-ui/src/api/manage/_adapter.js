/**
 * 心飞货柜管理后台 API 适配层
 *
 * 后端 itxinfei-smartcabinet 的约定与若依脚手架不同：
 * 1. 分页参数是 pageIndex（从 1 起）/ pageSize，不是 pageNum / pageSize；
 * 2. 列表返回 Pager{ pageIndex, pageSize, totalPage, totalCount, currentPageRecords }；
 * 3. 查询统一走 GET /xxx/search，不是 GET /xxx/list；
 * 4. 大部分资源只提供 查询/详情/修改/删除，没有新增（POST），部分没有删除。
 *
 * 这里集中做参数与响应结构转换，保持各业务 api 文件的函数签名与原页面一致。
 */

// 若依分页参数 -> 后端分页参数
export function toQuery(query) {
  const q = Object.assign({}, query || {})
  q.pageIndex = q.pageNum || q.pageIndex || 1
  q.pageSize = q.pageSize || 10
  delete q.pageNum
  return q
}

// 后端 Pager -> 若依表格格式 { rows, total }
export function toRows(pager) {
  if (!pager || !pager.currentPageRecords) {
    return { rows: [], total: 0 }
  }
  return {
    rows: pager.currentPageRecords,
    total: pager.totalCount || 0
  }
}

// 后端未提供该接口时抛出明确错误，避免静默 404 让人误以为功能可用
export function notImplemented(action) {
  return Promise.reject(new Error('后端未提供「' + action + '」接口，需在 itxinfei-smartcabinet 侧补齐'))
}
