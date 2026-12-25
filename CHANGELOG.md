e3db184|2026-12-06|docs: README 补充作者联系方式- `e3db184` 2026-12-06 docs: README 补充作者联系方式

## v0.1.1（2026-12-25）

### 修复

- fix: jjwt对齐0.13.0
- fix: axios 由 0.27.2 升级为精确版 1.22.0
- fix: 智能柜 ES 客户端迁移到 elasticsearch-java 9.5.7（移除 RestHighLevelClient）
- fix(analytics): 修复 GitHub Pages 云统计信标未加载

### 文档与维护

- docs: 官网与演示链接切换到 Cloudflare Pages
- chore: 补齐开源协作基建（CODEOWNERS / dependabot / 行为准则）
- docs(readme): 开头点明克隆后跑不起来是正常的，避免重复提问
- build: 加 .mvn/jvm.config 抑制 lombok 在 JDK25 的 Unsafe 弃用告警
- style: 字体栈统一 Noto Sans SC 优先，清理商业字体声明
- style: 全站字体改用免费可商用的思源黑体（Noto Sans SC），清除商业字体声明
- refactor: 管理端工具与样式去 ruoyi 命名，RuoYi 组件改 ProjectLink
- chore: vms-service 补 minio 配置段（RustFS，S3 兼容沿用原端口凭据）
- chore: 去除整仓 -SNAPSHOT，版本转正式（规范禁止 SNAPSHOT）
- chore: 清理 order-service 中已注释的 ShardingSphere starter 残留
- chore(security): SCA 依赖版本对齐（httpcore5 5.4.3 / httpclient5 5.6.3 / commons-compress 1.28.0 / poi 6.0.0 / minio 8.6.0 / guava 33.7.2-jre / commons-io 2.22.0 / commons-beanutils 1.11.0 / commons-collections 3.2.2 / httpclient 4.5.14）+ 明文凭据改环境变量注入
- chore: .gitignore 补充 .env 本地配置忽略规则
- docs: 补 .github issue/PR 模板（+bug/feat/pr）

