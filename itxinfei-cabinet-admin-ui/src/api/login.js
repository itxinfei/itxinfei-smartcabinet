import request from '@/utils/request'

/**
 * 后台管理员登录
 * 对应 itxinfei-smartcabinet user-service：POST /user/login
 * LoginReq: loginName / password / code / clientToken / loginType(0=后台)
 * LoginResp: userId / userName / roleCode / token / success / msg
 */
export function login(data) {
  return request({
    url: '/user/login',
    headers: {
      isToken: false,
      repeatSubmit: false
    },
    method: 'post',
    data: {
      loginName: data.loginName,
      password: data.password,
      code: data.code,
      clientToken: data.clientToken,
      loginType: 0
    }
  })
}

/**
 * 退出登录
 * 后端为 JWT 无状态令牌，无服务端登出接口，本地清理即可
 */
export function logout() {
  return Promise.resolve()
}

/**
 * 获取图片验证码
 * 后端 GET /user/imageCode/{clientToken} 返回 image/jpeg 二进制，
 * 验证码文本以 clientToken 为 key 存 Redis，120 秒过期。
 * 前端直接用 <img> 指向该地址，不走 axios。
 */
export function getCodeImg(clientToken) {
  return import.meta.env.VITE_APP_BASE_API + '/user/imageCode/' + clientToken + '?t=' + Date.now()
}
