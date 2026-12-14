# 心飞货柜管理后台（前端工程）

本目录是 [itxinfei-smartcabinet](https://github.com/itxinfei/itxinfei-smartcabinet) 仓库内的前端子工程，与同仓的 Java 微服务（`itxinfei-cabinet-client` / `-common` / `-service`）配套，2026-12-14 由独立仓库 `itxinfei-cabinet-admin` 合并至此。

覆盖设备、设备类型、设备状态、点位、商品、商品分类、订单、补货工单、运维工单、合作商、策略、区域、员工九个运营域。

本工程由原帝可得前端 `dkd-vue` 改造而来：页面骨架沿用，接口层已按 smartcabinet 真实微服务契约全量重写，认证、分页、字典、路由守卫均对接本系统，不再调用若依原接口。

## 技术栈

| 组件 | 版本 |
| --- | --- |
| Node | 24.16.0（必须写全，见仓库 `.nvmrc` 口径） |
| Vue | 3.5.46 |
| Vite | 8.4.1 |
| Vue Router | 5.6.0 |
| Pinia | 4.1.0 |
| Element Plus | 2.14.9 |
| Sass | 1.108.2 |

包管理器统一 npm。本机 Windows 下 pnpm 创建 `.pnpm` 符号链接会失败（`os error 2`），不要使用。

## 快速开始

在仓库根目录下先进入本子工程：

```bash
cd itxinfei-cabinet-admin-ui
npm install
npm run dev         # 开发服务 http://localhost:8081
npm run build:prod  # 生产构建，产物 dist/
```

## 后端对接

### 微服务与开发态代理

网关 `itxinfei-cabinet-gateway`（9007）的路由当前为注释状态，`bootstrap.yml` 仍指向旧 consul，因此开发态由 `vite.config.js` 的 `SERVICES` 表按路径前缀直接分流到各服务端口：

| 服务 | 端口 | 前缀 |
| --- | --- | --- |
| user-service | 9006 | `/user` `/auth` `/role` `/partner` |
| vms-service | 9004 | `/vm` `/vmType` `/node` `/sku` `/skuClass` `/channel` `/policy` `/region` `/area` |
| order-service | 9008 | `/order` `/report` |
| task-service | 9005 | `/task` `/taskType` `/taskDetails` `/taskStatusType` |
| status-service | 9003 | `/status` `/statusType` |

网关路由补全后可收敛为单条代理。

### 认证

- 登录：`POST /user/login`，body `{ loginName, password, code, clientToken, loginType: 0 }`
- 返回：`{ userId, userName, roleCode, token, success, regionId, msg, isRepair }`，无 code 字段，以 `success` 判定
- 图形验证码：`GET /user/imageCode/{clientToken}`，直接返回 jpeg，验证码文本以 clientToken 为 key 存 redis 120 秒
- 鉴权：后续请求头 `Authorization: Bearer {token}`
- 登出：JWT 无状态，前端清本地缓存即可，不请求服务端

登录成功后用户信息与 token 一并落 `localStorage`，刷新页面直接恢复，不再调用二次接口。

### 分页

后端统一 `Pager<T>`：入参 `pageIndex`（默认 1）/ `pageSize`（默认 10），出参 `pageIndex` / `pageSize` / `totalPage` / `totalCount` / `currentPageRecords`。前端 `src/api/manage/_adapter.js` 负责与表格组件的 `{ rows, total }` + `pageNum` 互转。

### 字典

后端未提供字典接口，`src/utils/dict.js` 内置 `vm_status` / `task_status` / `order_status` 三张表（取自 `VMSystem` 常量）。`business_type` / `emp_status` / `task_create_type` 后端既无常量也无接口，暂返回空数组。

## 接口现状

已对接：设备、设备类型、点位、商品、商品分类、区域、合作商、策略、员工、订单、工单、工单类型、渠道的查询与详情。

后端尚未提供（前端 `notImplemented` 显式抛出提示，不静默失败）：

- 新增：设备、点位、设备类型、商品分类、区域、合作商、策略、工单类型
- 删除：设备、商品、商品分类、区域、合作商、策略
- 订单：详情、新增、修改、删除
- 角色：`RoleController` 目前为空壳，无任何方法
- 字典：上述三张缺表

补齐入口在 itxinfei-smartcabinet 各微服务 controller。

## 目录结构

```
src/
├── api/            # 接口层，manage/ 下按业务域拆分，_adapter.js 做契约适配
├── assets/         # 样式与图片
├── components/     # 通用组件（分页、字典标签、上传、编辑器等）
├── layout/         # 布局骨架
├── router/         # 静态路由，无动态菜单
├── store/          # Pinia：user（含本地持久化）、permission（静态路由）
├── utils/          # request、dict、ruoyi 工具函数
└── views/          # 页面，业务页在 manage/
```

## License

MIT，衍生自 RuoYi-Vue3（Copyright (c) 2018 RuoYi）。
