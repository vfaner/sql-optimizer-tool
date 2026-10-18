# 更新日志

版本号遵循 [语义化版本](https://semver.org/lang/zh-CN/)。最新版本见 [Gitee Releases](https://gitee.com/super_rgh/muopt/releases) / [GitHub Releases](https://github.com/vfaner/muopt/releases)。

## v1.1.1（2026-10-07）

### 新增

- **Docker 部署**：新增多阶段构建 `Dockerfile`、`docker-compose.yml`，容器内非 root 运行、内置健康检查。
- **Kubernetes 部署**：新增 `deploy/k8s/` 全套清单（Namespace / PVC / Deployment / Service / Ingress）与部署说明。
- README / 官网部署文档同步补充 Docker 与 K8s 部署步骤。

### 修复

- 修复 GBK 编码工程在扫描、一键替换后文件被破坏的问题：自动识别 UTF-8 / GBK 并按原编码写回，备份改为字节级拷贝。
- 修复 `java -jar` 方式下在线更新始终提示"不是以可执行 jar 方式运行"的问题（Spring Boot 3.2 fat jar 自定位失败）。

### 安全加固

- 在线更新：下载地址服务端固定仓库，强制 SHA-256 哈希校验，且仅允许本机执行。
- 登录防爆破：在账号锁定之外增加同 IP 失败次数上限。
- 服务端异常不再向页面泄漏内部信息，未匹配路径默认拒绝。

### 优化

- 收敛重复的任务管理与侧边栏代码，移除无用依赖。

## v1.1.0（2026-10-02）

- **账号体系**：注册 / 登录 / 个人中心改密，连续失败 5 次锁定 30 分钟，密码加密落库不回传。
- **SQL 信创转换模块**：手工 + 扫描双模式，18 种目标方言毫秒级规则转换，可叠加 AI 润色，支持图片 OCR 提取 SQL。
- **AI「禁用推理思考」开关**：默认关闭推理模型思考链，Max Tokens 全留给 SQL 输出，长 SQL 不再被截断。
- **在线自更新**：关于页自动对比 GitHub / Gitee 最新版本，一键下载替换并重启。
- **执行计划与数据源多库增强**：更多库型接入与计划解析完善。
- README 全面改版。

## v1.0.0（2026-09-11）

- 首个公开版本。
- **SQL 优化**：AST 智能索引建议、AI 深度改写（失败自动降级规则改写）、项目扫描批量优化。
- **数据源配置**：19+ 驱动内置，外置 jar 覆盖，自定义 JDBC 接入。
- **AI 模型配置**：多模型互斥启用，OpenAI 兼容 + Anthropic 双协议，连通性测试。
- **执行计划可视化**：表格 / 树形 / 图形三视图，操作着色与成本评估。
