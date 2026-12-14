# 心飞货柜管理后台 · 设计规范（DESIGN.md）

本文件是 `itxinfei-cabinet-admin-ui` 的唯一视觉真源。页面只用下面的 token 与组件约定，禁止裸色值、裸间距、裸字号。

## 技术前提

Vue 3.5.46 + Vite 8.4.1 + Element Plus 2.14.9 + Sass 1.108.2，包管理器 npm（Windows 下 pnpm 建符号链接会 `os error 2`）。

## 令牌真源

令牌来自两处，**不要另起第三套**：

1. `src/assets/styles/variables.module.scss` —— SCSS 变量（若依口径），用 `:export` 供 JS 读取；
2. Element Plus 的 CSS 变量 `--el-*` —— 页面样式层直接引用，不重复定义同名变量。

| 语义 | SCSS 变量 | 页面写法 | 用途 |
|---|---|---|---|
| 品牌主色 | `$blue` `#324157` | `var(--el-color-primary)` | 主按钮、选中态、链接 |
| 成功 | `$green` `#30B08F` | `var(--el-color-success)` | 完成、在线 |
| 危险 | `$red` `#C03639` | `var(--el-color-danger)` | 删除、故障、离线 |
| 警告 | `$yellow` `#FEC171` | `var(--el-color-warning)` | 待处理、库存不足 |
| 信息 | `$tiffany` `#4AB7BD` | `var(--el-color-info)` | 中性提示 |
| 侧栏底 | `$base-menu-background` `#304156` | — | 仅布局层使用 |
| 侧栏选中字 | `$base-menu-color-active` `#f4f4f5` | — | 仅布局层使用 |
| 正文 | — | `var(--el-text-color-primary)` | 表格正文、表单值 |
| 次要文字 | — | `var(--el-text-color-secondary)` | 说明、时间戳 |
| 占位 | — | `var(--el-text-color-placeholder)` | 输入框 placeholder |
| 页面底 | — | `var(--el-bg-color-page)` | 内容区底色 |
| 卡片面 | — | `var(--el-bg-color)` | 表格、面板 |
| 分割线 | — | `var(--el-border-color-light)` | 表格行线、卡片描边 |

## 间距 / 圆角 / 字号

- 间距只用 4 / 8 / 12 / 16 / 24 / 32 六档；表单行距 16，卡片内边距 24，区块之间 32。
- 圆角：按钮与输入框 `var(--el-border-radius-base)`（4），弹窗 `var(--el-border-radius-base)` 保持默认 4，标签 2。
- 字号：12 辅助 / 13 紧凑 / 14 正文 / 16 区块标题 / 20 卡片数值。**28、32 目前没有 token，出现即须先在 `variables.module.scss` 建档，不许裸写。**

## 控件尺寸

- 按钮、输入框、选择器统一 `size="default"`（32px 高）；顶栏与登录页可用 `size="large"`（40px）。其它高度不新增。
- 表格默认行高 46；需要双行信息时用 `min-height` 撑开，不写死 `height`。

## 组件约定

- **表格**：统一 `el-table` + `el-pagination`（`src/components/Pagination`），操作列不默认 `fixed="right"`；列宽先做预算，不把列压到文字截断。
- **弹窗**：统一 `el-dialog`，宽度 640（表单）/ 900（详情），`destroy-on-close`。
- **状态**：在线 / 离线 / 故障用 `el-tag` 的 success / info / danger，不新造色，不用闪烁圆点。
- **未实现接口**：后端缺的 POST/DELETE 由 `src/api/manage/_adapter.js` 的 `notImplemented` 显式报错；页面上要给出明确的"暂未开放"提示，**不许静默失败或假装成功**。
- **五态齐全**：空态、加载态、错误态、超长文本、超多数据（分页或虚拟滚动）。

## 禁则

- 不写裸色值、裸 `px` 间距、裸字号；不新增 `:deep()`；不使用 `!important`；模板不写静态 `style="..."`。
- 卡片不同时用 `box-shadow` 和 `1px` 描边——后台统一用描边。
- 不用渐变文字、紫蓝渐变、毛玻璃、emoji 图标、卡片套卡片超过两层。

## 已知缺口（改页面时先补令牌）

1. 没有 28 / 32 字号 token，大屏指标与首页数字目前只能靠 Element 默认值兜底；
2. 没有独立的 `space` / `radius` 令牌层，间距仍靠手写 px 维持一致；
3. `element-ui.scss` 是若依遗留文件名，内部已按 Element Plus 调整，改样式前先读它避免重复定义。