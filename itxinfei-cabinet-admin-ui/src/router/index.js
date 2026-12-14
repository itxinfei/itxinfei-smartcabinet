import { createWebHistory, createRouter } from 'vue-router'
/* Layout */
import Layout from '@/layout'

/**
 * 路由配置项
 *
 * hidden: true                   // 不在侧边栏显示
 * alwaysShow: true               // 始终显示根路由
 * redirect: noRedirect           // 面包屑中不可点击
 * name:'router-name'             // 路由名称，keep-alive 需要
 * meta : {
    noCache: true                 // 不缓存
    title: 'title'                // 侧边栏与面包屑标题
    icon: 'svg-name'              // 图标，对应 src/assets/icons/svg
    breadcrumb: false             // 不在面包屑显示
    activeMenu: '/xxx'            // 高亮指定侧边栏
  }
 *
 * 说明：itxinfei-smartcabinet 不提供动态菜单接口，业务路由在此静态声明。
 */

// 公共路由
export const constantRoutes = [
  {
    path: '/redirect',
    component: Layout,
    hidden: true,
    children: [
      {
        path: '/redirect/:path(.*)',
        component: () => import('@/views/redirect/index.vue')
      }
    ]
  },
  {
    path: '/login',
    component: () => import('@/views/login'),
    hidden: true
  },
  {
    path: '/:pathMatch(.*)*',
    component: () => import('@/views/error/404'),
    hidden: true
  },
  {
    path: '/401',
    component: () => import('@/views/error/401'),
    hidden: true
  },
  {
    path: '',
    component: Layout,
    redirect: '/index',
    children: [
      {
        path: '/index',
        component: () => import('@/views/home/index'),
        name: 'Index',
        meta: { title: '首页', icon: 'dashboard', affix: true }
      }
    ]
  },
  {
    path: '/manage',
    component: Layout,
    redirect: '/manage/vm',
    children: [
      {
        path: 'vm',
        component: () => import('@/views/manage/vm/index'),
        name: 'VmManage',
        meta: { title: '设备管理', icon: '设备管理' }
      },
      {
        path: 'vmType',
        component: () => import('@/views/manage/vmType/index'),
        name: 'VmTypeManage',
        meta: { title: '设备类型', icon: 'list' }
      },
      {
        path: 'vmStatus',
        component: () => import('@/views/manage/vmStatus/index'),
        name: 'VmStatusManage',
        meta: { title: '设备状态', icon: 'monitor' }
      },
      {
        path: 'node',
        component: () => import('@/views/manage/node/index'),
        name: 'NodeManage',
        meta: { title: '点位管理', icon: '点位管理' }
      },
      {
        path: 'sku',
        component: () => import('@/views/manage/sku/index'),
        name: 'SkuManage',
        meta: { title: '商品管理', icon: '商品管理' }
      },
      {
        path: 'skuClass',
        component: () => import('@/views/manage/skuClass/index'),
        name: 'SkuClassManage',
        meta: { title: '商品分类', icon: 'tree' }
      },
      {
        path: 'order',
        component: () => import('@/views/manage/order/index'),
        name: 'OrderManage',
        meta: { title: '订单管理', icon: '订单管理' }
      },
      {
        path: 'task/business',
        component: () => import('@/views/manage/task/business'),
        name: 'BusinessTask',
        meta: { title: '补货工单', icon: '工单管理' }
      },
      {
        path: 'task/operation',
        component: () => import('@/views/manage/task/operation'),
        name: 'OperationTask',
        meta: { title: '运维工单', icon: 'bug' }
      },
      {
        path: 'partner',
        component: () => import('@/views/manage/partner/index'),
        name: 'PartnerManage',
        meta: { title: '合作商管理', icon: 'peoples' }
      },
      {
        path: 'policy',
        component: () => import('@/views/manage/policy/index'),
        name: 'PolicyManage',
        meta: { title: '策略管理', icon: '策略管理' }
      },
      {
        path: 'region',
        component: () => import('@/views/manage/region/index'),
        name: 'RegionManage',
        meta: { title: '区域管理', icon: 'chart' }
      },
      {
        path: 'emp',
        component: () => import('@/views/manage/emp/index'),
        name: 'EmpManage',
        meta: { title: '员工管理', icon: 'people' }
      }
    ]
  }
]

// 动态路由（本工程暂无需要按权限动态挂载的详情页）
export const dynamicRoutes = []

const router = createRouter({
  history: createWebHistory(),
  routes: constantRoutes,
  scrollBehavior(to, from, savedPosition) {
    if (savedPosition) {
      return savedPosition
    }
    return { top: 0 }
  }
})

export default router
