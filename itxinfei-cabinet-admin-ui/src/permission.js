import router from './router'
import { ElMessage } from 'element-plus'
import NProgress from 'nprogress'
import 'nprogress/nprogress.css'
import { getToken } from '@/utils/auth'
import useUserStore from '@/store/modules/user'
import useSettingsStore from '@/store/modules/settings'

NProgress.configure({ showSpinner: false })

const whiteList = ['/login']

/**
 * 心飞货柜管理后台路由守卫
 *
 * 与原若依脚手架的区别：后端不提供动态菜单（无 /getRouters），所以不做
 * generateRoutes 动态挂载，业务路由全部在 router/index.js 静态声明。
 */
router.beforeEach((to, from, next) => {
  NProgress.start()
  if (getToken()) {
    if (to.meta && to.meta.title) {
      useSettingsStore().setTitle(to.meta.title)
    }
    if (to.path === '/login') {
      next({ path: '/' })
      NProgress.done()
      return
    }
    if (useUserStore().roles.length === 0) {
      useUserStore().getInfo()
    }
    next()
  } else {
    if (whiteList.indexOf(to.path) !== -1) {
      next()
    } else {
      next(`/login?redirect=${to.fullPath}`)
      NProgress.done()
    }
  }
})

router.afterEach(() => {
  NProgress.done()
})
