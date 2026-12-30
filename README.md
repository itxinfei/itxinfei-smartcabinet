<p align="center"><img src="docs/brand/banner.png" alt="心飞货柜 · ITXINFEI SMART CABINET" width="100%"/></p>

<h1 align="center">心飞货柜</h1>

<p align="center">
  <b>智能售货柜运营平台：设备、点位、合作商、订单、补货工单与设备状态的微服务后端，配套 Vue3 运营后台与三端静态演示</b><br/>
  3 个一级 Maven 模块（service 下嵌套 8 个子模块、9 个启动类）+ 78 个页面的 Vue3 运营后台，Spring Boot 4.0.10 + JDK 25 + Spring Cloud 2025.1.5 + SCA 2025.1.0.0
</p>

<p align="center">
  <b>GitHub Pages</b>　
  <a href="https://itxinfei-smartcabinet.pages.dev/"><b>🌐 官网</b></a> ·
  <a href="https://itxinfei-smartcabinet.pages.dev/demo/admin/"><b>🖥 运营后台演示</b></a> ·
  <a href="https://itxinfei-smartcabinet.pages.dev/demo/app/"><b>🛒 客户端演示</b></a> ·
  <a href="https://itxinfei-smartcabinet.pages.dev/demo/device/"><b>🔧 补货运维端演示</b></a>
</p>

<p align="center">
  <b>Cloudflare</b>　
  <a href="https://itxinfei-smartcabinet.pages.dev/"><b>🌐 官网</b></a> ·
  <a href="https://itxinfei-smartcabinet.pages.dev/demo/admin/"><b>🖥 运营后台演示</b></a> ·
  <a href="https://itxinfei-smartcabinet.pages.dev/demo/app/"><b>🛒 客户端演示</b></a> ·
  <a href="https://itxinfei-smartcabinet.pages.dev/demo/device/"><b>🔧 补货运维端演示</b></a>
</p>

<p align="center">
  <a href="https://gitee.com/itxinfei/itxinfei-smartcabinet" target="_blank">Gitee</a> ·
  <a href="https://github.com/itxinfei/itxinfei-smartcabinet" target="_blank">GitHub</a> ·
  <a href="https://gitee.com/itxinfei/itxinfei-smartcabinet/releases">版本发布</a>
</p>

<p align="center">
  <a href="https://gitee.com/itxinfei/itxinfei-smartcabinet/stargazers"><img src="https://gitee.com/itxinfei/itxinfei-smartcabinet/badge/star.svg?theme=gvp" alt="star"></a>
  <a href="https://gitee.com/itxinfei/itxinfei-smartcabinet/members"><img src="https://gitee.com/itxinfei/itxinfei-smartcabinet/badge/fork.svg?theme=gvp" alt="fork"></a>
</p>

<p align="center">
  <img src="docs/badges/jdk.svg" alt="Java 25"/>
  <img src="docs/badges/spring-boot.svg" alt="Spring Boot 4.0.10"/>
  <img src="docs/badges/spring-cloud.svg" alt="Spring Cloud 2025.1.5"/>
  <img src="docs/badges/spring-cloud-alibaba.svg" alt="Spring Cloud Alibaba 2025.1.0.0"/>
  <img src="docs/badges/license.svg" alt="License Apache-2.0"/>
</p>

<p align="center"><b>简体中文</b> · <a href="README.en.md">English</a></p>

<p align="center"><sub>演示站为静态 mock 数据，不对接真实后端与设备；入口访问码 <code>itxinfei</code>（Cloudflare 与 GitHub Pages 一致），三端演示账号均为 <code>admin / 123456</code> 已预填，登录页直接点「登录」即可。完整后端需按「启动」本地部署。GitHub Pages 为备用镜像。</sub></p>

---

> **⚠️ 先说清楚：克隆下来跑不起来是正常的**
>
> 本仓库只开放源码，不含建库脚本。数据库表结构与初始化数据随商业授权 / 私有化部署交付，克隆后启动连不上数据源属于预期现象，不是文件漏传。
>
> - **只想知道长什么样** → 点上面的演示地址，静态 mock 数据，不用装任何东西。
> - **要能真跑起来** → 拿预置虚拟机镜像（数据库、缓存、注册中心、消息队列全部配好，导入即用），或走私有化交付同时获取建库脚本。
> - **只想读代码、看架构** → 完全不受影响。
>
> 联系方式见文末。

## 60 秒看懂

售货柜运营规模上来后，设备、点位、区域、合作商、商品货道、订单与补货运维工单会交织在一起，单一后台难以支撑。这套工程按业务域拆成微服务：vms 管设备 / 点位 / SKU / 货道，user 管登录鉴权 / 员工 / 角色 / 合作商，order 管订单，production（工单）管补货与运维工单，status 管设备状态，microapp 与 microapp-gateway 面向 C 端小程序，client 面向设备侧接入；运营后台是同仓的 Vue3 工程。

| 你关心的事 | 心飞货柜怎么处理 |
| --- | --- |
| 设备、点位、合作商、区域规模上去后单一后台撑不住 | 后端按 vms / user / order / production / status / microapp 等域拆服务，运营后台与后端同仓 |
| 大量售货机定时任务，Spring Task 扛不住 | XXL-JOB 3.5.0 分布式调度（`xxl-job-core` 依赖 7 处） |
| 订单量大、查询慢、要按地理位置检索 | Elasticsearch 承载订单与设备位置检索（`elasticsearch` 依赖 24 处） |
| 售货机消息端点多、维护成本高 | MQTT / EMQ 统一设备通信（`mqtt` 依赖 3 处），设备侧经 client 服务接入 |
| 对象存储依赖付费 OSS | MinIO 8.5.17 自建对象存储（`minio` 依赖 6 处） |
| 运营后台要能直接跑起来 | `itxinfei-cabinet-admin-ui`（Vue3 + Vite + Element Plus，78 个 `.vue`，Node 24.16.0） |
| 想先看界面又不想起后端 | `docs/demo/` 静态 mock（运营后台 / 客户端 / 补货运维端），访问码 `itxinfei` |

> 这是一套**智能售货柜 / 无人零售的学习与二次开发工程**。产品规划为「运营后台 + 合作商后台 + 运营 APP + 运维 APP + 用户小程序 + 设备端」六端，但当前仓库实际交付的是运营后台源码、后端微服务与三端静态演示，其余端见文末[边界](#边界)。

---

## 三条主线

```text
运营主线   区域/点位/合作商(vms+user) → 设备/货道/SKU(vms) → 订单(order) → 补货/运维工单(production)
           → 设备状态上报(status) → 运营后台 admin-ui 统一管理

C 端主线   用户小程序 → microapp-gateway(9010) → microapp(9009) → order / vms / user（演示为静态 mock）

设备主线   售货机 → client(9093，开门/出货/状态上报) → MQTT/EMQ → status / order / production
           定时与分片调度由 XXL-JOB 承担，订单与位置检索落 Elasticsearch，图片落 MinIO
```

以上是模块职责与调用关系的梳理。设备出货、MQTT 消息、ES 检索、XXL-JOB 调度与支付分账等运行时行为未在完整环境验证，见文末[边界](#边界)。

---

## 关键数字

| 指标 | 结果 | 口径 |
| --- | --- | --- |
| 一级 Maven 模块 | **3 个** | 根 `pom.xml` 聚合 common / service / client（2026-12-19 实测） |
| 可启动应用 | **9 个** | service 下 7 个业务 / 网关服务 + gateway-microapp + client（`*Application` 实测） |
| Java 源文件 | **337 个** | 不含 `target/`，2026-12-19 实测 |
| Controller | **31 个** | `*Controller.java` 实测（MyBatis-Plus 依赖 13 处） |
| 运营后台页面 | **78 个 `.vue`** | `itxinfei-cabinet-admin-ui/src` 实测 |
| 数据库脚本 | **5 个分库 SQL** | 根目录 `SQL.zip`（lkd_vms 220KB 等，约 244KB，需解压） |
| 在线演示端 | **3 个** | 运营后台 / 客户端 / 补货运维端，均为静态 mock |
| 技术基线 | **Boot 4.0.10 / JDK 25** | Spring Cloud 2025.1.5 · SCA 2025.1.0.0 · MyBatis-Plus 3.5.18.1 |
| 构建验证 | **全量 compile 通过** | 2026-12-19 本机根 `mvn -DskipTests compile` EXIT=0 |

<sub>数字来自仓库源码结构、`package.json`、SQL 压缩包与本机构建统计，不是性能压测数据；演示站只证明界面，不证明后端。</sub>

---

## 为什么选它

| 差异点 | 做到什么 |
| --- | --- |
| **售货柜领域建模完整** | 区域、点位、商圈、合作商、设备类型、货道、SKU、工单与订单均有对应服务与表结构 |
| **工单拆分细化** | 运营工单（补货）与运维工单（装机 / 维修 / 撤机）分域，production 服务承载任务与工单 |
| **设备通信有落点** | client 服务面向设备侧接入，MQTT 依赖对接 EMQ，状态经 status 服务汇聚 |
| **中间件组合贴近真实运营** | Elasticsearch 订单 / 位置检索、MinIO 对象存储、XXL-JOB 分片调度、Redis 缓存、Nacos 注册配置 |
| **运营后台同仓可跑** | 2026-12-14 合并原 `itxinfei-cabinet-admin`，Vue3 + Vite + Element Plus + Pinia，`.nvmrc` 固化 24.16.0 |
| **C 端网关独立** | `gateway-microapp`（9010）+ `microapp`（9009）面向小程序端，与运营后台网关分离 |
| **附带三端可点演示** | `docs/demo/` 静态站覆盖运营后台、客户端、补货运维端，不起后端就能看界面原型 |

<details>
<summary>展开：后端模块与端口明细</summary>

### 后端服务（端口来自各模块 `application.yml`，2026-12-19 实测）

| 模块 | 端口 | 职责 |
| --- | --- | --- |
| `itxinfei-cabinet-gateway` | 配置中无端口 / 路由 | 运营后台主网关（历史约定 9007，当前 `application.yml` 仅 Nacos 配置，路由待补，见边界） |
| `itxinfei-cabinet-gateway-microapp` | 9010 | C 端小程序网关（应用名 `microapp-gateway`） |
| `itxinfei-cabinet-microapp` | 9009 | C 端小程序业务服务 |
| `itxinfei-cabinet-vms-service` | 9004 | 设备 / 点位 / 货道 / SKU / 渠道 / 区域 |
| `itxinfei-cabinet-user-service` | 9006 | 登录鉴权、员工、角色、合作商 |
| `itxinfei-cabinet-order-service` | 9008 | 订单服务 |
| `itxinfei-cabinet-production-service` | 9005 | 工单 / 生产任务（应用名 `task-service`） |
| `itxinfei-cabinet-status-service` | 9003 | 设备状态上报 |
| `itxinfei-cabinet-client` | 9093 | 设备侧接入（开门 / 出货 / 状态上报，含启动类） |
| `service_common` | — | service 内公共模块，不独立启动 |

### 共享与前端

- `itxinfei-cabinet-common`：公共工具、统一返回体与基础能力。
- `itxinfei-cabinet-admin-ui`：运营后台（Vue 3 + Vite + Element Plus + ECharts + Pinia + Vue Router + Axios，78 个 `.vue`），默认开发端口 8081，`.nvmrc=24.16.0`。

</details>

---

## 界面

> ⚠️ 以下为仓库自带静态演示站 `docs/demo/` 的 **mock 截图**（2026-12-15 用 Chrome 实拍），数据全为前端假数据，**不对接真实后端与柜机、非 192.168.20.88 运行环境**；真实设备状态、订单与工单需后端与设备接入后替换。合作商后台、运营 / 运维 APP、用户小程序暂无截图。

<table>
<tr>
<td align="center" width="50%">
  <img src="docs/screenshots/demo-admin-01.png" alt="运营后台工作台" width="100%" style="border:1px solid #e5e7eb;border-radius:6px;"/>
  <br/><sub><b>运营后台 · 工作台</b> · 销售 / 工单 / 设备概览（mock）</sub>
</td>
<td align="center" width="50%">
  <img src="docs/screenshots/demo-admin-02.png" alt="运营后台设备列表" width="100%" style="border:1px solid #e5e7eb;border-radius:6px;"/>
  <br/><sub><b>运营后台 · 设备列表</b> · 柜机与点位（mock）</sub>
</td>
</tr>
<tr>
<td align="center" width="50%">
  <img src="docs/screenshots/demo-app.png" alt="客户端" width="100%" style="border:1px solid #e5e7eb;border-radius:6px;"/>
  <br/><sub><b>客户端</b> · 选品 / 下单界面（mock）</sub>
</td>
<td align="center" width="50%">
  <img src="docs/screenshots/demo-device.png" alt="补货运维端" width="100%" style="border:1px solid #e5e7eb;border-radius:6px;"/>
  <br/><sub><b>补货运维端</b> · 补货 / 运维工单（mock）</sub>
</td>
</tr>
</table>

完整可点界面见[在线演示](https://itxinfei-smartcabinet.pages.dev/demo/)。`image/` 目录另存 39 张课程时期的产品原型与设计稿截图（`2-*.png`），为历史教学资料，与 `docs/screenshots/` 的在线演示实拍不同。

---

## 架构

```text
端侧      运营后台 admin-ui(Vue3) · 客户端 demo/app · 补货运维 demo/device（静态演示）
          产品规划另含合作商后台 / 运营 APP / 运维 APP / 用户小程序 / 设备端（当前无独立源码）
网关层    gateway-microapp(9010，C 端) · cabinet-gateway（运营主网关，路由待补，历史 9007）
服务层    vms(9004) · user(9006) · order(9008) · production/task(9005) · status(9003) · microapp(9009)
设备层    client(9093) · MQTT/EMQ 设备通信 · 开门 / 出货 / 状态上报
共享层    cabinet-common · service_common
数据层    MySQL（SQL.zip 五库）· Redis · Elasticsearch · MinIO · XXL-JOB · Nacos
```

<p align="center"><img src="docs/smartcabinet-architecture.svg" alt="心飞货柜分层架构" width="92%"/></p>

<details>
<summary>展开：网关现状、配置与中间件口径</summary>

- 运营后台主网关 `itxinfei-cabinet-gateway` 的 `application.yml` 当前仅配置 Nacos 注册 / 配置地址（`192.168.20.88:8848`），**未配置 server.port 与路由**；历史约定端口 9007，路由在配置中为注释状态。开发态运营后台通过 Vite 前缀代理直连各服务（如 `/dev-api/user`、`/dev-api/auth`、`/dev-api/role`、`/dev-api/partner → 127.0.0.1:9006`，`/dev-api/vms → 127.0.0.1:9004`）绕行。
- C 端网关 `gateway-microapp`（9010）与 `microapp`（9009）为独立小程序链路。
- 根 POM 已统一到 Spring Boot 4.0.10 / JDK 25 / Spring Cloud 2025.1.5 / SCA 2025.1.0.0 / MyBatis-Plus 3.5.18.1；`consul` 依赖在个别模块残留（旧配置中心迁移痕迹），当前注册配置以 Nacos 为准。
- 架构图中 Elasticsearch、MinIO、EMQ、XXL-JOB 均有对应依赖（ES 24 处、MinIO 6 处、MQTT 3 处、XXL-JOB 7 处），但运行时连通性与业务效果未在完整环境验证。

</details>

---

## 技术栈

| 层 | 选型 |
| --- | --- |
| 后端 | JDK 25 · Spring Boot **4.0.10** · Spring Cloud 2025.1.5 · Spring Cloud Alibaba 2025.1.0.0 |
| 持久 | MyBatis-Plus 3.5.18.1（spring-boot4-starter + jsqlparser）· MySQL 驱动 · Druid 连接池 |
| 缓存 / 检索 / 存储 | Spring Data Redis · Elasticsearch（订单 / 位置检索）· MinIO 8.5.17（对象存储） |
| 设备通信 / 调度 | MQTT（对接 EMQ）· XXL-JOB 3.5.0（分布式分片调度） |
| 治理 | Nacos Discovery + Config · Spring Cloud Gateway（2 个网关模块）· OpenFeign（3 处）· SpringDoc OpenAPI（4 处） |
| 运营前端 | Vue 3 · Vite · Element Plus · ECharts · Pinia · Vue Router · Axios · vuedraggable · vue-quill（`itxinfei-cabinet-admin-ui`） |
| 构建与 CI | Maven 多模块（根 POM 聚合 3 模块，service 嵌套 8 子模块）· GitHub Actions 仅官网 Pages 部署 workflow，后端编译需本地执行 |

<sub>版本取自根 `pom.xml`、各模块 `pom.xml` 与前端 `package.json` 实测（2026-12-19）；Nacos、MySQL、Redis、Elasticsearch、MinIO、EMQ、XXL-JOB 等运行版本以部署手册与现场环境为准。</sub>

---

## 启动

**前置环境**：JDK 25、Maven 3.9+、Node 24.16.0（前端 `.nvmrc` 已固化）、MySQL、Redis、Nacos；Elasticsearch、MinIO、EMQ、XXL-JOB 调度中心为按需启用（不启用时相关检索 / 图片 / 设备消息 / 定时任务功能不可用，启动日志可能出现连接告警，以各服务日志为准）。

**第 1 步：解压并导入数据库脚本。** 根目录 `SQL.zip` 内含 5 个分库脚本（`lkd_vms.sql`、`lkd_user.sql`、`lkd_order.sql`、`lkd_production.sql`、`lkd_status.sql`），按服务对应库分别导入：

```bash
# 解压后按服务建库导入（库名以脚本内 CREATE DATABASE / USE 为准）
unzip SQL.zip -d sql-extracted
mysql -uroot -p < sql-extracted/SQL/lkd_vms.sql
mysql -uroot -p < sql-extracted/SQL/lkd_user.sql
mysql -uroot -p < sql-extracted/SQL/lkd_order.sql
mysql -uroot -p < sql-extracted/SQL/lkd_production.sql
mysql -uroot -p < sql-extracted/SQL/lkd_status.sql
```

> 脚本以表结构为主，种子数据、字典与账号需自行准备；`itxinfei-cabinet-client/src/main/resources/db/schema-h2.sql` 为内嵌 H2 示例，不替代 MySQL 初始化。

**第 2 步：构建后端。**

```bash
git clone https://gitee.com/itxinfei/itxinfei-smartcabinet.git
cd itxinfei-smartcabinet
mvn -DskipTests clean install
```

2026-12-19 本机根 `mvn -DskipTests compile` EXIT=0（3 个一级模块、service 嵌套子模块全部编译通过）。

**第 3 步：启动后端服务。** 先起 Nacos、MySQL、Redis（按需 ES / MinIO / EMQ / XXL-JOB），再按依赖启动：

```bash
# 核心服务（端口见上表），例如：
mvn -pl itxinfei-cabinet-service/itxinfei-cabinet-user-service -am spring-boot:run   # 9006
mvn -pl itxinfei-cabinet-service/itxinfei-cabinet-vms-service -am spring-boot:run      # 9004
mvn -pl itxinfei-cabinet-service/itxinfei-cabinet-order-service -am spring-boot:run     # 9008
mvn -pl itxinfei-cabinet-service/itxinfei-cabinet-production-service -am spring-boot:run # 9005
mvn -pl itxinfei-cabinet-service/itxinfei-cabinet-status-service -am spring-boot:run    # 9003
# C 端链路：gateway-microapp(9010) + microapp(9009)；设备侧 client(9093)
```

> 各服务端口、Nacos 地址与数据源以自身 `application.yml` 与 Nacos 配置为准；主网关 `itxinfei-cabinet-gateway` 当前无端口 / 路由配置，开发态可先用前端 Vite 代理直连各服务。

**第 4 步：启动运营后台前端（默认 8081）。**

```bash
cd itxinfei-cabinet-admin-ui
npm install
npm run dev        # Vite 开发服务器；npm run build:prod 生产构建
```

前端 `vite.config.js` 已配置 `/dev-api/user`、`/dev-api/vms` 等前缀代理到 `127.0.0.1:9006`、`9004` 等服务；联调其他服务时按实际端口补充代理。前端独立说明见 [`itxinfei-cabinet-admin-ui/README.md`](itxinfei-cabinet-admin-ui/README.md)。

**配置替换提醒：**

- 各服务 `application.yml` 中 Nacos（当前指向 `192.168.20.88:8848`）、MySQL、Redis、ES、MinIO、MQTT、XXL-JOB 地址与口令为开发 / 运行环境默认值，部署必须替换为实际值并通过 Nacos 配置或环境变量注入。
- 根目录 [`心飞智能柜虚拟机.md`](心飞智能柜虚拟机.md) 记录的 `192.168.200.128`、`root/123456`、Consul `8500`、MySQL `root/root123` 是课程教学镜像时期的环境，公网不可达，**不得用于生产**。
- 开发默认口令与内网地址不得直接用于生产；真实支付、设备密钥与对象存储凭据不要提交进仓库。

**只想看界面、不起后端：** 直接访问[在线演示](https://itxinfei-smartcabinet.pages.dev/demo/)，入口访问码 `itxinfei`（Cloudflare 与 GitHub Pages 一致）；演示账号 `admin / 123456` 已预填，直接点「登录」即可（静态演示不校验密码），所有写操作只在前端模拟。

> 以上启动步骤依据 `pom.xml`、各服务 `application.yml`、`SQL.zip`、前端 `package.json` 与 `vite.config.js` 整理；设备通信、支付分账、ES / MinIO / XXL-JOB 集成未在完整环境跑通，首次启动请以各服务日志为准。

---

## 文档与资源

| 内容 | 位置 |
| --- | --- |
| 在线演示（运营后台 / 客户端 / 补货运维端） | [`docs/demo/`](docs/demo/)（部署产物见官网 `/demo/`） |
| 分层架构图 | [`docs/smartcabinet-architecture.svg`](docs/smartcabinet-architecture.svg) |
| 数据库脚本（5 个分库，需解压） | [`SQL.zip`](SQL.zip) |
| 运营后台前端 | [`itxinfei-cabinet-admin-ui/`](itxinfei-cabinet-admin-ui/)（包名 `itxinfei-cabinet-admin-ui`，含独立 README） |
| 课程原型 / 设计稿截图（39 张，历史资料） | [`image/`](image/) |
| 教学虚拟机说明（历史环境） | [`心飞智能柜虚拟机.md`](心飞智能柜虚拟机.md) |
| 官网静态产物（Astro 构建） | [`docs/index.html`](docs/index.html)（源码在 Astro 母版工程，勿手改构建产物） |
| 商业交付方案 | [`docs/paid/商业交付方案-smartcabinet.md`](docs/paid/商业交付方案-smartcabinet.md)　|　[Word 版](docs/paid/商业交付方案-smartcabinet.docx) |
| 贡献指南 / 行为准则 / 安全策略 | [`CONTRIBUTING.md`](CONTRIBUTING.md) · [`CODE_OF_CONDUCT.md`](CODE_OF_CONDUCT.md) · [`SECURITY.md`](SECURITY.md) |
| 开源协议 | [`LICENSE`](LICENSE)（Apache-2.0） |
| 公众号二维码 | [`docs/心飞为你飞.jpg`](docs/心飞为你飞.jpg) |

---

## 上游来源与归属

本项目并非从零原创，包含第三方 / 公开项目成分（依据本地提交记录、包结构与代码特征核对）：

- **RuoYi-Vue3（MIT，Copyright (c) 2018 RuoYi）**：管理端前端基座来源。
- **帝可得 dkd-vue**：`itxinfei-cabinet-admin-ui/` 由其改造而来，原始许可待核实。

本仓 LICENSE 仅覆盖我方改写与新增的部分，不构成对上游代码的再许可。如需将上游部分用于闭源商用，请自行联系原作者取得授权；来源说明另见根目录 NOTICE。

## 边界

诚实说清楚，免得你踩坑：

- **「六端」是产品规划，不是仓库全部交付物**：当前仓库实际包含运营后台 Vue3 源码（`itxinfei-cabinet-admin-ui`）、后端微服务与 `docs/demo/` 三端静态 mock；合作商后台、运营 APP、运维 APP、用户小程序、设备端**没有独立前端工程源码**，`docs/demo/app`、`docs/demo/device` 仅为静态演示页。
- **后端部分写操作与模块尚未补齐**（2026-12-19 代码复核）：设备 / 点位 / 设备类型 / 商品分类 / 区域 / 合作商 / 策略 / 工单类型的部分 POST 新增、设备与商品的 DELETE、订单详情与增改删尚未完整实现；`RoleController` 仍为空壳；`business_type`、`emp_status`、`task_create_type` 三张字典表缺失。接入真实运营前需逐项补齐并测试。
- **主网关路由现状**：`itxinfei-cabinet-gateway`（历史约定 9007）当前 `application.yml` 只有 Nacos 配置、无端口与路由，路由在配置中为注释；开发态靠运营后台 Vite 前缀代理直连 user(9006) / vms(9004) 等服务，生产部署需补全网关路由、鉴权与 Nacos 配置。
- **数据库脚本为压缩包且以结构为主**：`SQL.zip` 内 5 个分库脚本约 244KB，需解压后按服务导入；种子数据、字典与账号需自行准备，仓库未提供 docker-compose / Dockerfile（2026-12-19 实测）。
- **设备与中间件集成未做运行时验证**：MQTT / EMQ 设备通信、出货校验、离线补单、故障工单闭环、Elasticsearch 检索、MinIO 图片、XXL-JOB 调度在代码与依赖中存在，但未连接真实柜机与完整中间件环境验证；支付 / 分账 / 退款 / 对账未接入真实渠道。
- **教学镜像信息已过时**：`心飞智能柜虚拟机.md` 与旧 README 中的 `192.168.200.128`、`root/123456`、Consul `8500`、MySQL `root/root123` 为课程时期环境，公网不可达，不得直接用于生产；旧 Consul 配置在个别模块残留，当前以 Nacos 为准。
- **无压测报告与安全审计**：关键数字是源码结构、`package.json`、SQL 压缩包与本机编译统计，不是性能或生产数据；接真实柜机、支付与用户数据前请自行完成容量、安全、密钥、设备协议与备份评估。

---

## 开源版与商业交付

> 本仓商业交付方案（模块划分、价格、工期、验收口径与常见问题）：[在线查看方案](docs/paid/商业交付方案-smartcabinet.md)　|　[下载 Word 版](docs/paid/商业交付方案-smartcabinet.docx)

Apache-2.0 开源，源码自由使用，这部分不收费。上面边界那节是实话：开源版提供售货柜领域的微服务骨架、运营后台源码与建表脚本，但设备协议、支付分账、网关路由与生产部署仍需补齐。

| 项目 | 开源版（本仓库） | 商业交付 |
| --- | --- | --- |
| 设备 | 静态演示，不连柜机 | 接柜机通信协议（MQTT / EMQ 侧），做出货校验、离线补单、故障工单闭环 |
| 支付 | 演示数据 | 微信 / 支付宝支付通道对接，含分账、退款、对账与异常单处理 |
| 点位与分成 | 示例数据 | 按点位合作模式做分成规则、结算单与对账单 |
| 前端 | 运营后台 Vue3 源码 + 三端静态演示 | 合作商后台、运营 / 运维 APP、用户小程序按品牌与业务交付 |
| 部署 | 本地启动命令 | 后端 + 运营后台 + 中间件编排部署，含监控、告警与网关路由 |
| 业务改造 | 自己改 | 商品、货道、补货策略、运维工单按实际运营流程重做 |

常见合作方式：平台私有化部署、按设备规模做多租户与高并发改造、按年维护。

报价按模块算，不按仓库算。咨询写明「货柜 商业咨询」，说清柜机数量、通信方式（是否已有厂商协议）和支付通道，我按这个出方案与报价。

## 授权与联系

本项目基于 [Apache License 2.0](LICENSE) 开源，可免费使用、修改与分发，详见 [LICENSE](LICENSE)。

- 邮箱：[itxinfei@gmail.com](mailto:itxinfei@gmail.com)
- QQ：747011882 · QQ 群：[661543188](https://qm.qq.com/cgi-bin/qm/qr?k=gNgch-wCkfUu-QbI7DZSudrax2BN7vY0)
- 微信公众号：心飞为你飞（回复 `itxinfei-smartcabinet` 获取演示入口与资料）

<div align="center">
  <img src="docs/心飞为你飞.jpg" alt="心飞为你飞 公众号二维码" width="160"/>
</div>

- Gitee：[gitee.com/itxinfei/itxinfei-smartcabinet](https://gitee.com/itxinfei/itxinfei-smartcabinet)
- GitHub：[github.com/itxinfei/itxinfei-smartcabinet](https://github.com/itxinfei/itxinfei-smartcabinet)

---

## FAQ

**「六端」都在这个仓库里吗？**
产品规划是六端（运营后台、合作商后台、运营 APP、运维 APP、用户小程序、设备端），但当前仓库实际只有运营后台 Vue3 源码、后端微服务和 `docs/demo/` 三端静态演示；其余端需另行开发或由商业交付补齐。

**运营后台怎么启动？**
`cd itxinfei-cabinet-admin-ui`，`npm install` 后 `npm run dev`（默认 8081，Node 24.16.0）；开发态通过 Vite 代理把 `/dev-api/user`、`/dev-api/vms` 等转发到本地 9006、9004 等服务，详见该目录 README。

**后端端口和网关是怎么安排的？**
vms 9004、user 9006、order 9008、production 9005、status 9003、microapp 9009、microapp-gateway 9010、client 9093；运营主网关（历史 9007）当前无端口 / 路由配置，开发态靠前端代理直连，生产需补全。

**数据库脚本在哪里？**
根目录 `SQL.zip`，解压后是 `lkd_vms / lkd_user / lkd_order / lkd_production / lkd_status` 五个分库脚本，按服务导入；脚本以表结构为主，种子数据与字典需自行准备。

**演示环境怎么进？**
入口 `https://itxinfei-smartcabinet.pages.dev/demo/`（Cloudflare 与 GitHub Pages 同一访问码 `itxinfei`）；演示账号 `admin / 123456` 已预填，直接点「登录」即可，全部数据是 mock，不连后端与柜机。GitHub Pages 为备用镜像。

**这套系统适合拿来做什么？**
作为智能售货柜 / 无人零售微服务的学习与二次开发参考：看设备 / 点位 / 合作商 / 工单 / 订单的领域拆分、MQTT 设备接入与多中间件组合；可作为运营平台底座参考，不建议未经评估直接用于生产。

---

## 参与贡献

Issue 与 PR 都欢迎，方向先在 Issue 里聊清楚再动手。主分支统一为 `master`（不使用 `main`）；提交信息遵循 Conventional Commits（`type(scope): 中文简述`）；PR 前在仓库根目录执行 `mvn -q -DskipTests clean package`，运营后台改动在 `itxinfei-cabinet-admin-ui` 执行 `npm run build:prod`。详见 [`CONTRIBUTING.md`](CONTRIBUTING.md)。

---

<p align="center"><sub>心飞货柜 · JDK 25 · Spring Boot 4.0.10 · Spring Cloud 2025.1.5 · Apache-2.0</sub></p>