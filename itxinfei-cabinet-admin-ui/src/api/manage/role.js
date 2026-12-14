import { notImplemented } from './_adapter'

/**
 * 角色：后端 RoleController 目前只有 @RequestMapping("/role") 空壳，
 * 没有任何方法实现。这里返回空列表让员工页面的角色下拉不至于崩，
 * 其余操作明确报错。
 */
export function listRole(query) {
  return Promise.resolve({ rows: [], total: 0 })
}

export function getRole(roleId) {
  return notImplemented('角色详情')
}

export function addRole(data) {
  return notImplemented('角色新增')
}

export function updateRole(data) {
  return notImplemented('角色修改')
}

export function delRole(roleId) {
  return notImplemented('角色删除')
}
