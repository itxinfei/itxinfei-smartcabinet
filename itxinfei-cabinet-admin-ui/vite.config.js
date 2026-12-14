import { defineConfig, loadEnv } from 'vite'
import path from 'path'
import createVitePlugins from './vite/plugins'

/**
 * 心飞货柜管理后台
 *
 * 后端 itxinfei-smartcabinet 是 Spring Cloud 微服务，网关（9007）当前路由配置
 * 处于注释状态、注册中心仍是旧 consul 地址，开发态无法经网关转发，因此这里按
 * 业务前缀把 /dev-api 分流到各服务端口。等网关路由补全后，可整体收敛为单条代理。
 */
const SERVICES = {
  // user-service（9006）：登录鉴权、员工、角色、合作商
  '/dev-api/user': 'http://127.0.0.1:9006',
  '/dev-api/auth': 'http://127.0.0.1:9006',
  '/dev-api/role': 'http://127.0.0.1:9006',
  '/dev-api/partner': 'http://127.0.0.1:9006',
  // vms-service（9004）：设备、点位、SKU、渠道、政策、区域
  '/dev-api/vm': 'http://127.0.0.1:9004',
  '/dev-api/vmType': 'http://127.0.0.1:9004',
  '/dev-api/node': 'http://127.0.0.1:9004',
  '/dev-api/sku': 'http://127.0.0.1:9004',
  '/dev-api/skuClass': 'http://127.0.0.1:9004',
  '/dev-api/channel': 'http://127.0.0.1:9004',
  '/dev-api/policy': 'http://127.0.0.1:9004',
  '/dev-api/region': 'http://127.0.0.1:9004',
  '/dev-api/area': 'http://127.0.0.1:9004',
  // order-service（9008）：订单、报表
  '/dev-api/order': 'http://127.0.0.1:9008',
  '/dev-api/report': 'http://127.0.0.1:9008',
  // task-service（9005）：工单
  '/dev-api/task': 'http://127.0.0.1:9005',
  '/dev-api/taskType': 'http://127.0.0.1:9005',
  '/dev-api/taskDetails': 'http://127.0.0.1:9005',
  '/dev-api/taskStatusType': 'http://127.0.0.1:9005',
  // status-service（9003）：设备状态与故障
  '/dev-api/status': 'http://127.0.0.1:9003',
  '/dev-api/statusType': 'http://127.0.0.1:9003'
}

function buildProxy() {
  const proxy = {}
  Object.entries(SERVICES).forEach(([prefix, target]) => {
    proxy[prefix] = {
      target,
      changeOrigin: true,
      rewrite: (p) => p.replace(/^\/dev-api/, '')
    }
  })
  return proxy
}

// https://vitejs.dev/config/
export default defineConfig(({ mode, command }) => {
  const env = loadEnv(mode, process.cwd())
  const { VITE_APP_ENV } = env
  return {
    base: '/',
    plugins: createVitePlugins(env, command === 'build'),
    resolve: {
      alias: {
        '~': path.resolve(__dirname, './'),
        '@': path.resolve(__dirname, './src')
      },
      extensions: ['.mjs', '.js', '.ts', '.jsx', '.tsx', '.json', '.vue']
    },
    server: {
      port: 8081,
      host: true,
      open: false,
      proxy: buildProxy()
    },
    css: {
      postcss: {
        plugins: [
          {
            postcssPlugin: 'internal:charset-removal',
            AtRule: {
              charset: (atRule) => {
                if (atRule.name === 'charset') {
                  atRule.remove()
                }
              }
            }
          }
        ]
      }
    }
  }
})
