<p align="center"><img src="docs/brand/banner.png" alt="心飞货柜 · ITXINFEI SMART CABINET" width="100%"/></p>

<h1 align="center">心飞货柜 · 智能售货柜运营平台</h1>

<p align="center">
  <b>覆盖设备管理、点位合作、订单支付、补货运维完整链路，配套运营 / 合作商 / 运维多端与 C 端小程序</b><br/>
  3 个后端模块、337 个 Java 文件、78 个后台页面、6 大系统端，Spring Boot 4.0.10 + Spring Cloud 2025.1.5 + Spring Cloud Alibaba 2025.1.0.0
</p>

<p align="center">
  <b>GitHub Pages</b>　
  <a href="https://itxinfei.github.io/itxinfei-smartcabinet/"><b>🌐 官网</b></a> ·
  <a href="https://itxinfei.github.io/itxinfei-smartcabinet/demo/admin/"><b>🖥 运营后台演示</b></a> ·
  <a href="https://itxinfei.github.io/itxinfei-smartcabinet/demo/app/"><b>🛒 客户端演示</b></a> ·
  <a href="https://itxinfei.github.io/itxinfei-smartcabinet/demo/device/"><b>🔧 补货运维端演示</b></a>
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

<p align="center"><sub>演示站为静态 mock 数据，不对接真实后端与设备；入口访问码 <code>itxinfei</code>（Cloudflare 与 GitHub Pages 一致），三端演示账号均为 <code>admin / 123456</code> 已预填，登录页直接点「登录」即可。完整后端需按「2.6 仓库目录结构」与部署文档本地启动。GitHub Pages 为备用镜像。</sub></p>

---

定位：一套智能售货柜运营平台，覆盖设备管理、点位合作、订单支付完整链路，配套运营 / 合作商 / 运维多端与 C 端小程序。

### 痛点与解法

| 你关心的 | 这套怎么解 |
|---|---|
| 设备、点位规模上去后单一后台撑不住 | 2.0 拆成运营后台、合作商后台、运营 APP、运维 APP、用户小程序、设备端六大块 |
| 大量售货机定时任务，Spring Task 扛不住 | XXL-JOB 分布式集群分片调度 |
| 订单量大，MySQL 查询变慢、扩容难 | Elasticsearch 存订单，完成即不变，查询更快 |
| 售货机消息端点多、维护成本高 | EMQ 统一微服务通知与设备通信 |
| 对象存储依赖付费 OSS | MinIO 自建轻量 OSS |

## 1.系统背景

 随着心飞货柜公司运营规模的扩大， 设备数量及点位数量迅速增长，合作点位主数量不断增加，原有的单一的管理后台已经无法满足日常管理的需要。 为此心飞货柜公司决定对平台进行一次大版本的升级：主要是将系统做了切分，整体系统分成六大块：

（1）运营管理后台：管理人员使用

（2）合作商后台：为合作的商家（点位主）提供数据查询

（3）运营管理APP：运营人员使用，主要功能是处理运营工单

（4）运维管理APP：运维人员使用，主要功能是处理运维工单

（5）用户小程序：C端用户使用的微信小程序，废除原有的h5移动端。

（6）设备端：封装售货机逻辑

![](image/2-100.png)

另外将设备监控部分从原有系统中抽离，使用开源项目心飞物控来实现对设备的监控，并与心飞货柜进行对接。

### 1.2 产品原型&设计稿

产品原型：

https://app.mockplus.cn/run/prototype/tPerX4XrY4/BSJNfay9MlZ/oA1CE0pr_?dt=iPhone&ha=1&la=1&ps=1

设计稿：

https://app.mockplus.cn/run/design/WWk4pKFL3gM?dt=iPhone&ha=1&la=1&ps=1 

### 1.3 产品需求对比分析

#### 1.3.1 运营管理后台【升级】

##### （1）点位管理

 同一个城市中会部署和运营大量的售货机，单一的区域难以管理和运营相当多数量的设备，所以将设备按照区域进行了分组，抽象出了区域的概念，区域下包含点位，点位上部署着机器。这里的区域不是v1.0中所说的行政区域，而是指根据运营需要划分的区域。

 同时原来运维人员和运营人员和售货机关联的关系取消，将这些人员直接和区域做关联，该区域下的这些运维和运营人员负责该区域下所有设备的运营和运维工作。

![](image/2-102.png)

 点位新增了商圈的属性，这样之后可以根据商圈进行商品设置的智能推荐。

![](image/2-103.png)

另外增加了合作商（点为主）增删改查功能。合作商和点位属于1对多关系，也就是一个合作商可以拥有多个点位。

![](image/2-104.png)

通过下面的图，我们可以清晰的理解区域、点位、设备、人员之间的关系

![](image/2-121.png)

##### （2）设备管理

 售货机种类多种多样，设备类型管理为设备进行分类，主要对设备货道数量、货道容量进行设置。

![](image/2-101.png)

设备管理新增“智能排货”

![](image/2-112.png)

##### （3）人员管理

增加了人员管理

![](image/2-106.png)

人效统计、人效排名，正向激励制度让公司良性发展。

![](image/2-109.png)

通过工作量列表，可以看到每个人的完成工单数、进行中工单以及拒绝工单。

![](image/2-110.png)

![](image/2-111.png)

##### （4）对账管理

优化分账管理功能，可以查看合作商分成数据以及具体分成详情。

![](image/2-113.png)

##### （5）统计分析

工作台聚合了销售数据统计、工单数据统计、销售数据趋势分析、商品销量排行榜、用户访问统计和异常设备监控。

![](image/2-123.png)

##### （6）工单

优化工单管理，将工单拆分为运营工单、运维工单，对工单进行细化管理。运营工单为补货工单；运维工单为装机工单、维修工单、撤机工单。

实现智能补货工单、自动维修工单。

#### 1.3.2 合作商后台【新增】

新增合作商后台，用于合作商查看收益，合作商可以查看每日收益，具体点位收益，收益数据导出。

![](image/2-115.png)

合作商可以在对账管理页面查询每个点位收益，可以根据时间筛选对账单区间，可以导出对账详情。

![](image/2-116.png)

#### 1.3.3 运营&运维管理APP【新增】

新增运营APP，增加运营人员与运维人员执行工单入口，真正实现工单处理数字化。可以实时跟进工单实施进度，查看历史工单情况，便于平台整体调度与货品调配。

工作台主要是用户查看自己待办工单任务，显示工作排名。系统会根据运营/运维人员接受工单情况来只能派发待办工单，用户可以直接查看工单详情，对工单进行接受与拒绝操作。

##### （1）待办工单

![](image/2-117.png)

##### （2）历史工单&进行工单

![](image/2-118.png)

#### 1.3.4 用户小程序【新增】

由原有的h5工程更换为用户小程序，可以为之后实现线下向线上导流提供基础。3.0版本计划在小程序中添加电商入口。

##### （1）地图导航

用户可以通过小程序进行地图搜索，查看附近售货机设备，之后通过导航指引到售货机处购买商品。这就是从线上向线下导流的具体实现。

![](image/2-119.png)

##### （2）下单支付

由原来的支付宝支付，更改为微信小程序微信支付。

##### （3）查看订单

可以在小程序中查看订单记录。

## 2.心飞货柜2.0系统设计

### 2.1 技术升级对比分析

![](image/1-8.png)

### 2.2 系统架构图v2.0

![](image/1-9.png)

可以看到由于2.0系统伴随着业务的增长，原有的Spring
Task已经遇到了瓶颈，不能满足同时处理大量售货机相关的定时任务了，这里我们引入了XXL-JOB来实现任务的分布式集群分片调度；随着订单量的增长，MySQL数据库的查询效率逐渐出现了比较慢的情况，而且扩容变得相对越来越困难，此时我们引入了ElasticSearch来实现订单的存储和搜索，因为订单数据一旦完成就基本不会再变更了，所以使用ElasticSearch能显著提高查询效率，而且为了增加购物体验，售货机上增加了地理位置的信息，将这些信息同步到ES中可以轻松的实现基于地理位置的范围搜索；我们将服务器端的各微服务之间的消息通知和售货机客户端的数据通信都统一替换成了EMQ，降低了后期维护成本的同事用一套消息系统打通了所有端点；用MinIO替换了阿里云收费的OSS，搭建了自己的轻量级OSS文件系统；对接微信小程序实现用户一站式购物体验，等等更多的业务和技术上的升级。

### 2.3 库表设计v2.0

#### 2.3.1 售货机库

| 新增表             |                      |                                      |
| ------------------ | -------------------- | ------------------------------------ |
| tb_business        | 商圈表               |                                      |
| tb_region          | 区域表               |                                      |
| **变化表**         |                      |                                      |
| tb_channel         | 货道表               |                                      |
|                    | 新增price价格字段    | 为了实现同一商品在不同售货机价格不同 |
| tb_node            | 点位表               |                                      |
|                    | 新增region_id区域Id  | 新增区域业务                         |
|                    | business_id商圈id    | 新增商圈业务                         |
|                    | owner_id合作商Id     | 新增合作商业务                       |
|                    | owner_name合作商名称 | 新增合作商业务                       |
| tb_sku             | 商品表               |                                      |
|                    | 新增brand_name       | 新增商品品牌                         |
| tb_vending_machine | 售货机表             |                                      |
|                    | business_id商圈id    | 新增商圈业务                         |
|                    | 新增region_id区域Id  | 新增区域业务                         |
|                    | owner_id合作商Id     | 新增合作商业务                       |
|                    | owner_name合作商名称 | 新增合作商业务                       |
|                    | longitudes           | 经度                                 |
|                    | latitude             | 纬度                                 |
| tb_vm_type         | 售货机类型表         |                                      |
|                    | 新增model            | 类型编码                             |
|                    | Image                | 图片                                 |

#### 2.3.2 工单库

| 新增表          |                          |                   |
| --------------- | ------------------------ | ----------------- |
| tb_task_collect | 工单统计表               | 为了实现工单统计  |
| 变化表          |                          |                   |
| tb_job          | 任务表                   |                   |
|                 | 删除原来里面的执行时间列 | 改到XXL-JOB中配置 |
| tb_task         | 工单表                   |                   |
|                 | 添加区域字段region_id    | 新增区域相关逻辑  |
| tb_task_details |                          |                   |
|                 | 新增sku_id               |                   |
|                 | 新增sku_name             |                   |

#### 2.3.3 用户库

| 新增表     |                 |                        |
| ---------- | --------------- | ---------------------- |
| tb_partner | 合作商表        | 新增合作商业务         |
| 变化表     |                 |                        |
| tb_user    | 用户表          |                        |
|            | 新增mobile      | 手机号，接受登录验证码 |
|            | 新增region_id   | 区域逻辑               |
|            | 新增region_name | 区域逻辑               |
|            | 新增image       | 新增用户头像           |

### 2.4 工程结构调整

将我们项目提供的配套资料代码(第2天资料/代码)导入到工程中：

心飞货柜2.0的工程结构如下

![](image/2-202.png)

对比心飞货柜1.0，结构有如下变化

（1）新增小程序端服务

（2）新增C端网关，针对用户小程序端的专用网关

（3）新增服务公共模块

（4）将所有微服务整理到itxinfei-cabinet-service模块下，结构更加清晰

### 2.5 环境准备

为了让大家快速上手，我们给大家提供了配套的vm镜像文件（第2天资料），我们直接将镜像挂载到VMware Workstation 中，使用NAT方式连接。

镜像的ip地址为192.168.200.128 ，系统的登录名是root ，密码是123456

进入系统后，我们可以看到里面已经安装好我们必须的各种软件环境

![](image/2-203.png)

consul的控制台地址： http://192.168.200.128:8500/

mysql数据库的用户名与密码：root/root123

### 2.6 仓库目录结构（后端 + 前端同仓）

2026-12-14 起，原独立仓库 `itxinfei-cabinet-admin`（Vue3 运营后台）已合并进本仓，前后端同仓维护：

```
itxinfei-smartcabinet/
├── pom.xml                       # 聚合 POM（itxinfei-cabinet-parent）
├── itxinfei-cabinet-client/      # 对外 feign 客户端
├── itxinfei-cabinet-common/      # 公共模块
├── itxinfei-cabinet-service/     # 微服务集合（user / vms / order / task / status / gateway 等）
├── itxinfei-cabinet-admin-ui/    # 运营管理后台（Vue3 + Vite + Element Plus）
└── docs/                         # 演示站静态产物
```

前端启动方式见 [itxinfei-cabinet-admin-ui/README.md](itxinfei-cabinet-admin-ui/README.md)：先 `cd itxinfei-cabinet-admin-ui`，再 `npm install` / `npm run dev`（默认 http://localhost:8081）。

## 关键数字

以下来自上文的模块拆分与技术升级描述，是工程结构与版本统计，不是性能压测数据：

- **6 大系统块**：运营后台、合作商后台、运营 APP、运维 APP、用户小程序、设备端
- **5 项关键技术升级**：XXL-JOB 分片调度、Elasticsearch 订单检索、EMQ 消息统一、MinIO 自建 OSS、微信小程序
- 设备监控能力由独立开源项目「心飞物控」提供，与本平台对接

## 界面截图

> 以下为仓库自带在线演示站（`docs/demo/`，静态演示数据，不对接真实后端）的真实运行截图，2026-12-15 用 Chrome 实拍，未做修饰。

<div align="center">
<img src="docs/screenshots/demo-admin-01.png" alt="运营后台 · 工作台" width="100%">
</div>

<p align="center"><sub>运营后台 · 工作台</sub></p>

<div align="center">
<img src="docs/screenshots/demo-admin-02.png" alt="运营后台 · 设备列表" width="100%">
</div>

<p align="center"><sub>运营后台 · 设备列表</sub></p>

<div align="center">
<img src="docs/screenshots/demo-app.png" alt="客户端" width="100%">
</div>

<p align="center"><sub>客户端</sub></p>

<div align="center">
<img src="docs/screenshots/demo-device.png" alt="补货运维端" width="100%">

<p align="center"><sub>以上截图取自在线演示环境（全假数据，非生产实例）</sub></p>
</div>

<p align="center"><sub>补货运维端</sub></p>

## 边界

- README 中的内网地址（如 `192.168.*`）与账号口令为教学镜像 / 开发环境说明，公网不可达，部署到真实环境前必须替换。
- 演示站为静态页面，数据为示例，不连真实设备与支付渠道。
- 未做生产级压测与安全审计，接真实设备前请自行补齐。

## License

本项目基于 Apache-2.0 开源协议发布，详见 [LICENSE](LICENSE)。

## 开源版与商业交付

> 本仓商业交付方案（模块划分、价格、工期、验收口径与常见问题）：[在线查看方案](docs/paid/商业交付方案-smartcabinet.md)　|　[下载 Word 版](docs/paid/商业交付方案-smartcabinet.docx)

Apache-2.0 开源，源码自由使用，不收费。边界那节已经写明：演示站是静态页面，不连真实设备与支付渠道，也没做生产级压测与安全审计。

6 端结构、337 个 Java 文件、78 个后台页面是可以直接复用的底盘，落地时缺的是下面这些：

| 项目 | 开源版（本仓库） | 商业交付 |
| --- | --- | --- |
| 设备 | 静态演示，不连柜机 | 接你的柜机通信协议（MQTT / EMQX 侧），做出货校验、离线补单、故障工单闭环 |
| 支付 | 演示数据 | 微信 / 支付宝支付通道对接，含分账、退款、对账与异常单处理 |
| 点位与分成 | 示例数据 | 按你的点位合作模式做分成规则、结算单与对账单 |
| 部署 | 按文档本地启动 | 运营后台 + 客户端 + 补货运维端 + 后端编排部署，含监控与告警 |
| 业务改造 | 自己改 | 商品、货道、补货策略、运维工单按你的实际运营流程重做 |

常见合作方式：平台私有化部署、按设备规模做多租户与高并发改造、按年维护。

报价按模块算，不按仓库算。咨询写明「货柜 商业咨询」，说清柜机数量、通信方式（是否已有厂商协议）和支付通道。

## 联系

心飞系列项目之一，持续维护与迭代；有问题欢迎直接交流：

- 邮箱：[itxinfei@gmail.com](mailto:itxinfei@gmail.com)
- QQ：747011882 · QQ 群：[661543188](https://qm.qq.com/cgi-bin/qm/qr?k=gNgch-wCkfUu-QbI7DZSudrax2BN7vY0)
- 微信公众号：心飞为你飞 · 扫码关注
  <img src="docs/心飞为你飞.jpg" alt="心飞为你飞 公众号二维码" width="160">
- Gitee：[gitee.com/itxinfei](https://gitee.com/itxinfei) · GitHub：[github.com/itxinfei](https://github.com/itxinfei)
