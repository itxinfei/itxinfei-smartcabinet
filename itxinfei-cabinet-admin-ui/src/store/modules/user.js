import { login, logout } from '@/api/login'
import { getToken, setToken, removeToken } from '@/utils/auth'
import defAva from '@/assets/images/profile.jpg'

const useUserStore = defineStore(
  'user',
  {
    state: () => ({
      token: getToken(),
      id: '',
      name: '',
      roleCode: '',
      avatar: defAva,
      regionId: '',
      // 后端无独立「用户信息」接口，登录响应即用户信息，这里从本地缓存恢复
      roles: [],
      permissions: []
    }),
    actions: {
      // 登录
      login(userInfo) {
        return new Promise((resolve, reject) => {
          login(userInfo).then(res => {
            // 后端 LoginResp 不带 code 字段，成功与否看 success
            if (!res || res.success !== true) {
              reject(new Error((res && res.msg) || '登录失败'))
              return
            }
            setToken(res.token)
            this.token = res.token
            this.id = res.userId
            this.name = res.userName
            this.roleCode = res.roleCode
            this.regionId = res.regionId
            this.roles = res.roleCode ? [res.roleCode] : []
            this.persist()
            resolve(res)
          }).catch(error => {
            reject(error)
          })
        })
      },
      // 用户信息：后端无 /getInfo 接口，从本地缓存恢复
      getInfo() {
        return new Promise((resolve) => {
          this.restore()
          resolve({
            user: { userId: this.id, userName: this.name, avatar: this.avatar },
            roles: this.roles,
            permissions: this.permissions
          })
        })
      },
      // 退出系统
      logOut() {
        return new Promise((resolve) => {
          logout().then(() => {
            this.token = ''
            this.id = ''
            this.name = ''
            this.roleCode = ''
            this.regionId = ''
            this.roles = []
            this.permissions = []
            removeToken()
            localStorage.removeItem('cabinet-user')
            resolve()
          }).catch(() => {
            removeToken()
            localStorage.removeItem('cabinet-user')
            resolve()
          })
        })
      },
      // 刷新页面后恢复登录态
      persist() {
        localStorage.setItem('cabinet-user', JSON.stringify({
          id: this.id,
          name: this.name,
          roleCode: this.roleCode,
          regionId: this.regionId
        }))
      },
      restore() {
        const raw = localStorage.getItem('cabinet-user')
        if (!raw) {
          return
        }
        try {
          const u = JSON.parse(raw)
          this.id = u.id
          this.name = u.name
          this.roleCode = u.roleCode
          this.regionId = u.regionId
          this.roles = u.roleCode ? [u.roleCode] : []
        } catch (e) {
          localStorage.removeItem('cabinet-user')
        }
      }
    }
  })

export default useUserStore
