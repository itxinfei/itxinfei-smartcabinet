> 说明：本文含内网环境地址，仅作演示 / 联调参考。

<p align="center"><img src="docs/brand/banner.png" alt="ITXINFEI SMART CABINET" width="100%"/></p>

<h1 align="center">ITXINFEI Smart Cabinet · Smart Vending Operation Platform</h1>

<p align="center">
  <b>Device management, site partnership, order payment and restocking/maintenance in one chain, with operations / partner / maintenance portals and a customer mini program</b><br/>
  3 backend modules, 337 Java files, 78 admin pages, 6 system ends; Spring Boot 4.0.10 + Spring Cloud 2025.1.5 + Spring Cloud Alibaba 2025.1.0.0
</p>

<p align="center">
  <b>GitHub Pages</b>　
  <a href="https://itxinfei.github.io/itxinfei-smartcabinet/"><b>🌐 Home</b></a> ·
  <a href="https://itxinfei.github.io/itxinfei-smartcabinet/demo/admin/"><b>🖥 Admin Demo</b></a> ·
  <a href="https://itxinfei.github.io/itxinfei-smartcabinet/demo/app/"><b>🛒 Customer Demo</b></a> ·
  <a href="https://itxinfei.github.io/itxinfei-smartcabinet/demo/device/"><b>🔧 Restock/Maintenance Demo</b></a>
</p>

<p align="center">
  <b>Cloudflare</b>　
  <a href="https://itxinfei-smartcabinet.pages.dev/"><b>🌐 Home</b></a> ·
  <a href="https://itxinfei-smartcabinet.pages.dev/demo/admin/"><b>🖥 Admin Demo</b></a> ·
  <a href="https://itxinfei-smartcabinet.pages.dev/demo/app/"><b>🛒 Customer Demo</b></a> ·
  <a href="https://itxinfei-smartcabinet.pages.dev/demo/device/"><b>🔧 Restock/Maintenance Demo</b></a>
</p>

<p align="center">
  <a href="https://gitee.com/itxinfei/itxinfei-smartcabinet" target="_blank">Gitee</a> ·
  <a href="https://github.com/itxinfei/itxinfei-smartcabinet" target="_blank">GitHub</a> ·
  <a href="https://gitee.com/itxinfei/itxinfei-smartcabinet/releases">Releases</a>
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

<p align="center"><a href="README.md">简体中文</a> · <b>English</b></p>

<p align="center"><sub>The demos are static mock data and do not connect to real devices or payment channels. Entry code <code>itxinfei</code> (identical on Cloudflare and GitHub Pages); all three demo portals use <code>admin / 123456</code>, prefilled — just click login. A full backend deployment follows section "2.6 Repository layout" and the deployment docs. GitHub Pages is the backup mirror.</sub></p>

---

Positioning: a smart vending-cabinet operation platform covering device management, site partnership and order payment, with operations / partner / maintenance portals and a C-end mini program.

### Pain points & solutions

| What you care about | How this solves it |
|---|---|
| A single admin console cannot hold device and site scale | v2 splits into operations admin, partner console, operations app, maintenance app, customer mini program and device side — six blocks |
| Spring Task cannot handle many scheduled vending-machine jobs | XXL-JOB distributed cluster sharding scheduling |
| Large order volume slows MySQL queries and scaling | Elasticsearch stores completed orders for faster search |
| Many vending-machine message endpoints, high maintenance cost | EMQ unifies microservice notifications and device communication |
| Paid OSS object storage | MinIO self-hosted lightweight OSS |

## 1. System background

As the company's operation scale grew, the number of devices and sites rose rapidly and the number of partner site owners kept increasing; the original single admin console could no longer meet daily management needs. The platform was therefore upgraded to version 2, splitting the system into six blocks:

1. **Operations admin console** — for management staff
2. **Partner console** — for partner merchants (site owners) to query data
3. **Operations app** — operations staff handling replenishment work orders
4. **Maintenance app** — maintenance staff handling installation/repair/removal work orders
5. **Customer mini program** — WeChat mini program for C-end users, replacing the old H5
6. **Device side** — encapsulates vending-machine logic

Device monitoring was also extracted from the original system and implemented with the open-source ITXINFEI IoT project (心飞物控), integrated back into the cabinet platform.

### 1.2 Product prototype & design

- Product prototype: <https://app.mockplus.cn/run/prototype/tPerX4XrY4/BSJNfay9MlZ/oA1CE0pr_?dt=iPhone&ha=1&la=1&ps=1>
- Design draft: <https://app.mockplus.cn/run/design/WWk4pKFL3gM?dt=iPhone&ha=1&la=1&ps=1>

### 1.3 Requirement comparison

#### 1.3.1 Operations admin console (upgraded)

- **Site management**: machines are grouped by operation-defined regions (not administrative regions); regions contain sites and sites host machines. Operations/maintenance staff are associated with regions rather than individual machines, and are responsible for all devices in that region. Sites gain a business-district attribute for intelligent product recommendation. Partners (site owners) support full CRUD; one partner owns many sites (1-to-many).
- **Device management**: device types classify machines by channel count and capacity; "intelligent restocking" is added.
- **Staff management**: staff records, efficiency statistics and ranking, with a workload list showing completed / in-progress / rejected work orders.
- **Reconciliation management**: optimized profit-sharing with partner revenue data and details.
- **Statistics analysis**: the dashboard aggregates sales, work-order statistics, sales trends, product ranking, user visits and abnormal-device monitoring.
- **Work orders**: split into operations orders (replenishment) and maintenance orders (installation, repair, removal); intelligent replenishment and automatic repair orders are supported.

#### 1.3.2 Partner console (new)

Partners view daily revenue, per-site revenue and export data; the reconciliation page filters statements by time range and exports details.

#### 1.3.3 Operations & maintenance apps (new)

Operations and maintenance staff execute work orders on mobile, track progress in real time and review history; the workbench shows pending tasks and ranking, and dispatches tasks intelligently based on acceptance.

#### 1.3.4 Customer mini program (new)

The old H5 was replaced by a WeChat mini program to enable online-to-offline traffic: map search for nearby machines with navigation, WeChat Pay (replacing Alipay), and order history.

## 2. System design v2.0

### 2.1 Technology upgrade comparison

The v2 upgrade introduces XXL-JOB for distributed sharded scheduling of vending-machine scheduled tasks, Elasticsearch for completed-order storage and geo-based range search (machine location synced to ES), EMQ to unify server-to-server notifications and device communication, MinIO to replace paid Aliyun OSS with a self-hosted lightweight file system, and a WeChat mini program for one-stop shopping.

### 2.2 Architecture diagram v2.0

See `image/1-9.png` in the repository for the v2.0 system architecture.

### 2.3 Database design v2.0

**Vending-machine database**: new tables `tb_business` (business district), `tb_region` (region); changed tables `tb_channel` (adds `price` for per-machine pricing), `tb_node` (adds `region_id`, `business_id`, `owner_id`, `owner_name`), `tb_sku` (adds `brand_name`), `tb_vending_machine` (adds `business_id`, `region_id`, `owner_id`, `owner_name`, `longitudes`, `latitude`), `tb_vm_type` (adds `model`, `Image`).

**Work-order database**: new `tb_task_collect` (work-order statistics); changed `tb_job` (execution time moved to XXL-JOB config), `tb_task` (adds `region_id`), `tb_task_details` (adds `sku_id`, `sku_name`).

**User database**: new `tb_partner` (partner); changed `tb_user` (adds `mobile`, `region_id`, `region_name`, `image`).

### 2.4 Engineering structure adjustment

Compared with v1.0, v2.0 adds a mini-program service, a C-end gateway for the user mini program, a shared service-common module, and organizes all microservices under `itxinfei-cabinet-service` for clarity.

### 2.5 Environment preparation

The teaching image is mounted in VMware Workstation with NAT networking at `192.168.200.128` (root / 123456), with Consul console at `http://192.168.200.128:8500/` and MySQL root/root123. These are teaching-image defaults and must be replaced in any real deployment.

### 2.6 Repository layout (backend + frontend in one repo)

Since 2026-12-14 the former standalone `itxinfei-cabinet-admin` (Vue3 operations console) has been merged into this repository:

```
itxinfei-smartcabinet/
├── pom.xml                       # aggregator POM (itxinfei-cabinet-parent)
├── itxinfei-cabinet-client/      # external feign clients
├── itxinfei-cabinet-common/      # common module
├── itxinfei-cabinet-service/     # microservices (user / vms / order / task / status / gateway ...)
├── itxinfei-cabinet-admin-ui/    # operations console (Vue3 + Vite + Element Plus)
└── docs/                         # demo static output
```

Frontend startup: see [itxinfei-cabinet-admin-ui/README.md](itxinfei-cabinet-admin-ui/README.md); `cd itxinfei-cabinet-admin-ui`, then `npm install` / `npm run dev` (default http://localhost:8081).

## Key numbers

The figures below come from the module split and technology-upgrade description; they are engineering structure and version statistics, not load-test results:

- **6 system blocks**: operations admin, partner console, operations app, maintenance app, customer mini program, device side
- **3 backend Maven modules**: client, common, service; **337 Java files**; **78 Vue pages** in the merged admin UI
- **5 key technology upgrades**: XXL-JOB sharding, Elasticsearch order search, EMQ unified messaging, MinIO self-hosted OSS, WeChat mini program
- Device monitoring is provided by the independent ITXINFEI IoT project (心飞物控) and integrated with this platform

## Interface screenshots

> The following are real screenshots of the repo's bundled online demo (`docs/demo/`, static mock data, no real backend or devices), captured with Chrome on 2026-12-15 without retouching.

<div align="center">
<img src="docs/screenshots/demo-admin-01.png" alt="Admin console · Workbench" width="100%">
</div>

<p align="center"><sub>Admin console · Workbench</sub></p>

<div align="center">
<img src="docs/screenshots/demo-admin-02.png" alt="Admin console · Device list" width="100%">
</div>

<p align="center"><sub>Admin console · Device list</sub></p>

<div align="center">
<img src="docs/screenshots/demo-app.png" alt="Customer side" width="100%">
</div>

<p align="center"><sub>Customer side</sub></p>

<div align="center">
<img src="docs/screenshots/demo-device.png" alt="Restock/maintenance side" width="100%">
</div>

<p align="center"><sub>Restock/maintenance side</sub></p>

## Boundaries

- Intranet addresses (e.g. `192.168.*`) and account passwords in the README are teaching-image / development-environment notes, unreachable from the public network; replace them before real deployment.
- The demo site is static pages with sample data and does not connect to real devices or payment channels.
- No production-grade load testing or security audit has been done; complete your own verification before connecting real devices.

## License

Released under the Apache License 2.0; see [LICENSE](LICENSE).

## Contact

One of the ITXINFEI series projects, continuously maintained and iterated:

- Email: [itxinfei@gmail.com](mailto:itxinfei@gmail.com)
- QQ: 747011882 · QQ group: [661543188](https://qm.qq.com/cgi-bin/qm/qr?k=gNgch-wCkfUu-QbI7DZSudrax2BN7vY0)
- WeChat official account: 心飞为你飞 · scan to follow
  <img src="docs/心飞为你飞.jpg" alt="ITXINFEI WeChat official account QR code" width="160">
- Gitee: [gitee.com/itxinfei](https://gitee.com/itxinfei) · GitHub: [github.com/itxinfei](https://github.com/itxinfei)
