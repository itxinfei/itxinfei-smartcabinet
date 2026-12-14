import { constantRoutes } from '@/router'

/**
 * 权限路由 store
 *
 * 后端 itxinfei-smartcabinet 不提供 /getRouters 动态菜单，侧边栏与顶部导航
 * 直接使用 router/index.js 里静态声明的 constantRoutes。
 */
const usePermissionStore = defineStore(
  'permission',
  {
    state: () => ({
      routes: constantRoutes,
      addRoutes: [],
      defaultRoutes: constantRoutes,
      topbarRouters: constantRoutes,
      sidebarRouters: constantRoutes
    }),
    actions: {
      setRoutes(routes) {
        this.addRoutes = routes
        this.routes = constantRoutes.concat(routes)
      },
      setDefaultRoutes(routes) {
        this.defaultRoutes = constantRoutes.concat(routes)
      },
      setTopbarRoutes(routes) {
        this.topbarRouters = routes
      },
      setSidebarRouters(routes) {
        this.sidebarRouters = routes
      },
      // 保持与原脚手架相同的调用签名，实际不做动态挂载
      generateRoutes(roles) {
        return Promise.resolve([])
      }
    }
  })

export default usePermissionStore
