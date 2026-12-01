# MuOpt

[中文](README.md) | **English**

[![Gitee Star](https://gitee.com/super_rgh/muopt/badge/star.svg?theme=dark)](https://gitee.com/super_rgh/muopt/stargazers)
[![Gitee Fork](https://gitee.com/super_rgh/muopt/badge/fork.svg?theme=dark)](https://gitee.com/super_rgh/muopt/members)
[![License](https://img.shields.io/badge/license-Apache--2.0-green.svg)](LICENSE)
[![JDK](https://img.shields.io/badge/JDK-17%2B-blue.svg)](https://adoptium.net/)
[![Version](https://img.shields.io/badge/version-1.1.1-orange.svg)](https://gitee.com/super_rgh/muopt/releases)

> **A SQL optimization and cross-dialect conversion Swiss-army knife you can carry behind the firewall**
>
> Smart index suggestions · three execution-plan views · 18 dialect conversions · jar / Docker / Kubernetes · open source (Apache-2.0)

> 🎬 **Demo video (Bilibili, Chinese narration)**: [内网信创迁移神器！MuOpt 沐优：SQL 智能优化 + 18 种国产数据库方言转换，单个 Jar 包开箱即用！](https://www.bilibili.com/video/BV1vVYm6yEhf)
>
> <a href="https://www.bilibili.com/video/BV1vVYm6yEhf"><img src="docs/muopt.png" alt="MuOpt demo video" width="760"></a>

## 📌 Contents

- [Why MuOpt](#-why-muopt)
- [Core capabilities](#-core-capabilities)
- [Screenshots](#-screenshots)
- [Quick start](#-quick-start)
- [Deployment options](#-deployment-options)
- [Tech stack](#-tech-stack)
- [Supported databases](#-supported-databases)
- [Project layout](#-project-layout)
- [Docs & versions](#-docs--versions)
- [Notes](#-notes)
- [Contributing](#-contributing)
- [Contact & support](#-contact--support)

## 💡 Why MuOpt

As China's IT-application localization (信创/xinchuang) initiative rolls out across government and enterprise, a huge amount of legacy business code has to migrate from MySQL / Oracle to domestic databases such as Dameng, KingBase and GaussDB. At the same time, everyday slow-SQL troubleshooting lacks an IDE-independent, out-of-the-box tool:

- **SQL optimization has a high barrier**: DBA resources are scarce; frontline developers struggle to judge "does this query need an index, and on which columns". Raw EXPLAIN output is hard to read without intuitive visualization;
- **Dialect migration is enormous work**: a single project easily carries thousands of SQL statements scattered across MyBatis XML, Java annotations and `.sql` scripts; rewriting them by hand is tedious and error-prone;
- **Intranet environments lack tools**: many corporate networks cannot reach online services, and cloud tools fail security audits — a self-contained local tool that can be copied behind the firewall is needed.

MuOpt exists to solve exactly these three problems: **a Swiss-army knife for SQL optimization and xinchuang conversion that you can carry into an intranet**.

## ✨ Core capabilities

| Capability | Description |
|------------|-------------|
| 🎯 **Smart index suggestions** | Parses the AST with JSqlParser and extracts candidate columns from WHERE equality/range conditions, JOIN ON, ORDER BY and GROUP BY; suggestions are color-coded **orange (to create) / gray (already exists)**, auto-verified once a data source is connected |
| ✏️ **Manual optimization** | Paste a single query for instant analysis; AI deep rewriting falls back to local rule-based rewrites on timeout/failure |
| 🔍 **Scan optimization** | Extract SQL from MyBatis XML, Java strings and annotations (`@Select`/`@Insert`/`@Update`/`@Delete`); analyze each and replace in place with one click (auto `.bak` backup) |
| 🔄 **Xinchuang conversion** | Manual and batch modes; a rule engine converts across 18 database dialects in milliseconds (functions, types, pagination, auto-increment, date format strings), optionally followed by an AI dialect-polish pass; whole-project conversion writes results back to source files |
| 🤖 **AI deep optimization** (optional) | Configure multiple models (Bailian / DeepSeek / OpenAI / Anthropic and any OpenAI-compatible gateway), one active at a time; reasoning models' thinking chains can be disabled to prevent long-SQL truncation |
| 🔗 **Data source configuration** (optional) | A dozen-plus bundled drivers; once connected, index existence checks, redundant-index detection (DROP suggestions) and small/large-table-driving analysis become available |
| 📊 **SQL execution plan** | Runs EXPLAIN against the connected data source with **Table / Tree / Diagram** views (DBeaver-style), color-coded by operation type (full scan red, index green, join purple) plus cost evaluation |
| 🔐 **Accounts** | Login authentication (5 consecutive failures lock the account for 30 minutes, plus a per-IP failure cap) and self-service password change in the profile page |

## 🖼️ Screenshots

> The UI is in Chinese; captions below describe each screen.

| Optimize · Manual | Optimize · Scan |
|:---:|:---:|
| <img src="docs/muopt_opt_sd.png" width="560" alt="Manual optimization: index suggestions and AI rewriting"> | <img src="docs/muopt_opt_zd.png" width="560" alt="Scan optimization: batch SQL analysis and AI rewriting"> |
| **Index suggestions**, orange to create / gray existing | **Background job**, 8 concurrent AI rewrites, one-click write-back |

| Convert · Manual | Convert · Scan |
|:---:|:---:|
| <img src="docs/muopt_convert_sd.png" width="560" alt="Manual conversion: single-statement dialect conversion"> | <img src="docs/muopt_convert_zd.png" width="560" alt="Scan conversion: whole-project batch conversion"> |
| Single-statement conversion with image OCR and AI polish | Whole-project batch conversion with `.bak` backups |

| Execution plan | Data sources |
|:---:|:---:|
| <img src="docs/muopt_exp.png" width="560" alt="Execution plan: table / tree / diagram views"> | <img src="docs/muopt_db.png" width="560" alt="Data source configuration"> |
| Table / tree / diagram views with operation coloring | Multiple connections, exclusive enable, passwords encrypted at rest |

| AI models | Login & account |
|:---:|:---:|
| <img src="docs/muopt_ai.png" width="560" alt="AI model configuration"> | <img src="docs/muopt_login.png" width="360" alt="Login page"> |
| Multiple configs, exclusive enable, connectivity probes | Login lockout and self-service password change |

## 🚀 Quick start

### Requirements

| Deployment | Requirement |
|------------|-------------|
| Fat jar | JDK 17+ (Windows / macOS / Linux; no internet needed at runtime) |
| Docker / Compose | Docker 20.10+ (Compose v2 plugin) |
| Kubernetes | K8s 1.24+ with a StorageClass supporting PVCs |

### Option 1: Fat jar (simplest for intranets)

```bash
# 1. Build (requires Maven + JDK 17+)
mvn clean package

# 2. Run (default port 8080, binds 127.0.0.1 only)
java -jar target/muopt.jar
```

Visit <http://localhost:8080> and register/login on first use.

The build produces a single executable `muopt.jar` (~83MB; drivers for a dozen-plus databases and the frontend are bundled). Copy it to any intranet machine with **JDK 17+** and run it directly — no Maven or internet access required:

```bash
java -jar muopt.jar
# Optional overrides: port / bind address / config-store encryption secret
java -jar muopt.jar --server.port=8080 --server.address=0.0.0.0
```

### Option 2: Docker

```bash
# Build the image in the project root (multi-stage; no local Maven/JDK needed)
docker build -t muopt:1.1.1 .

# Run with named volumes for data and logs
docker run -d --name muopt \
  -p 8080:8080 \
  -v muopt-data:/app/data \
  -v muopt-logs:/app/logs \
  -e APP_CRYPTO_PASSWORD='replace-with-a-strong-secret' \
  -e APP_CRYPTO_SALT='replace-with-a-random-salt' \
  --restart unless-stopped \
  muopt:1.1.1
```

Visit <http://localhost:8080>. The image runs as a non-root user (UID 10001) with a built-in `HEALTHCHECK` on `/login.html`.

### Option 3: Docker Compose (recommended for single-host deployments)

```bash
export APP_CRYPTO_PASSWORD='replace-with-a-strong-secret'
export APP_CRYPTO_SALT='replace-with-a-random-salt'

docker compose up -d --build   # build & start
docker compose logs -f         # follow logs
docker compose down            # stop (data stays in named volumes)
```

### Option 4: Kubernetes

Manifests live in [`deploy/k8s/`](deploy/k8s/): Namespace, PVC, Deployment, Service and an Ingress example.

```bash
# 1. Build and push the image (kind/minikube: kind load / minikube image load)
docker build -t registry.example.com/muopt:1.1.1 .
docker push registry.example.com/muopt:1.1.1

# 2. Update the image in deploy/k8s/deployment.yaml and the host in ingress.yaml
# 3. Create the encryption Secret
cp deploy/k8s/secret.example.yaml deploy/k8s/secret.yaml
# edit secret.yaml, then:
kubectl apply -f deploy/k8s/secret.yaml

# 4. Deploy
kubectl apply -k deploy/k8s
kubectl -n muopt get pods,pvc,svc,ingress
```

> ⚠️ **Single-replica constraint**: MuOpt uses an embedded H2 file database that allows exactly one writer.
> The Deployment is pinned to `replicas: 1` with the `Recreate` strategy — do not switch to multiple replicas or rolling updates.
> See [deploy/k8s/README.md](deploy/k8s/README.md) for image preparation, upgrades, backup/restore and all configuration knobs.

### Data persistence & backup

| Deployment | Data location | Backup |
|------------|---------------|--------|
| Fat jar | `./data` (H2 file DB) and `./logs` in the working directory | Copy the whole directory |
| Docker / Compose | Named volumes `muopt-data`, `muopt-logs` | `docker run --rm -v muopt-data:/data -v "$PWD":/backup alpine tar czf /backup/muopt-data-$(date +%F).tar.gz -C /data .` |
| Kubernetes | `/app/data` on PVC `muopt-data` | `kubectl -n muopt exec deploy/muopt -- tar czf - -C /app/data . > muopt-data-$(date +%F).tar.gz` |

**`./data` / the PVC stores all accounts, data sources and AI configs — never delete it, and back it up before upgrading.**

### Common environment variables

| Variable | Default | Description |
|----------|---------|-------------|
| `APP_DATA_DIR` | `./data` (`/app/data` in the image) | Config-store directory; use an absolute path / persistent volume |
| `APP_CRYPTO_PASSWORD` | built-in | Encryption secret; **must be overridden in production and kept stable** |
| `APP_CRYPTO_SALT` | built-in | Encryption salt; same as above |
| `SERVER_ADDRESS` / `--server.address` | `127.0.0.1` (`0.0.0.0` in the image) | Bind address |
| `SERVER_PORT` / `--server.port` | `8080` | HTTP port |
| `APP_AI_SCAN_CONCURRENCY` | `8` | AI concurrency in scan mode |
| `APP_AI_SCAN_TIMEOUT` | `120` | Overall AI deadline in scan mode (seconds) |
| `APP_AI_SCAN_PER_REQUEST_TIMEOUT` | `45` | Per-request AI timeout (seconds) |
| `APP_AI_PROXY` / `HTTPS_PROXY` | empty | HTTP proxy for AI endpoints |

### Configure AI (optional)

On the "AI Models" page, add a configuration: pick the protocol (OpenAI-compatible / Anthropic), fill in the Base URL, model name and API key, optionally run "Test connectivity", then save and switch it on. Multiple models can be saved but only one is enabled at a time — enabling one automatically disables the others. The Base URL is free-form, so any OpenAI-compatible intranet gateway or self-hosted inference service works. Index analysis and rule-based rewriting work fine without an enabled model.

## 🛠️ Tech Stack

| Component | Technology |
|-----------|------------|
| Backend | Spring Boot 3.2, JSqlParser 4.9, HikariCP, JDK HttpClient |
| Frontend | Vue 3 CDN + Element Plus CDN (pure HTML, no build tool) |
| Data store | Embedded H2 file database (`./data`) + Spring Data JPA; passwords/API keys encrypted at rest with spring-security-crypto |
| AI API | OpenAI-compatible protocol (Bailian / DeepSeek / OpenAI / intranet gateways) + Anthropic Messages protocol |
| DB drivers | MySQL, PostgreSQL, Oracle, SQL Server, DB2, Dameng DM8, openGauss, KingBaseES, OceanBase, HighGo, YashanDB (all bundled) |
| Build & run | Maven, JDK 17+ |
| Deployment | Fat jar / Docker / Docker Compose / Kubernetes |
| Tests | JUnit 5 + Mockito (`mvn test`, 45 unit tests) |

## 📊 Supported Databases

**Conversion target dialects (18)**: MySQL, MariaDB, PostgreSQL, GaussDB, openGauss, KingBaseES, HighGo, Vastbase, Dameng, Oracle, YashanDB, SQL Server, DB2, OceanBase, TiDB, GBase, GoldenDB, ShenTong Oscar.

**Data source connection:**

| Database | Type ID | Driver | Default Port |
|----------|---------|--------|--------------|
| MySQL | `mysql` | **mysql-connector-j (bundled)** | 3306 |
| MariaDB | `mariadb` | **mariadb-java-client (bundled)** | 3306 |
| Oracle | `oracle` | **ojdbc8 (bundled)** | 1521 |
| PostgreSQL | `postgresql` | **postgresql (bundled)** | 5432 |
| SQL Server | `sqlserver` | **mssql-jdbc (bundled)** | 1433 |
| DB2 | `db2` | **jcc (bundled)** | 50000 |
| Dameng DM8 | `dameng` | **DmJdbcDriver18 (bundled)** | 5236 |
| GaussDB | `gaussdb` | PostgreSQL driver (PG wire protocol) | 5432 |
| openGauss | `opengauss` | **opengauss-jdbc (bundled)** | 5432 |
| KingBaseES V8 | `kingbase` | **kingbase8 (bundled)** | 54321 |
| OceanBase | `oceanbase` | **oceanbase-client (bundled)** | 2881 |
| TiDB | `tidb` | MySQL driver (MySQL wire protocol) | 4000 |
| HighGo | `highgo` | **HgdbJdbc (bundled)** | 5866 |
| YashanDB | `yashandb` | **yashandb-jdbc (bundled)** | 5436 |
| Vastbase | `vastbase` | PostgreSQL-compatible driver by default; vendor driver when a jar path is given | 5432 |
| ShenTong Oscar | `oscar` | PostgreSQL-compatible driver by default; vendor driver when a jar path is given | 8080 |
| GBase 8a | `gbase` | Vendor jar required (server-local path) | 5258 |
| H2 | `h2` | **h2 (bundled)** | — |
| Custom | `custom` | Full JDBC URL + driver class name; supply a server-local jar path (file or directory, `;`-separated) and use "scan jar" to discover the driver class | — |

All bundled drivers come from Maven Central and ship inside the fat jar. Databases without a Central artifact follow a compatibility strategy: TiDB / GaussDB use the matching wire-protocol driver; Vastbase / Oscar default to the PostgreSQL-compatible driver and switch to the vendor driver when a jar path is given; GBase 8a needs the vendor jar; everything else goes through the "custom" type. If your database version is incompatible with a bundled driver, fill in the newer vendor jar path on that data source — no repackaging required.

## 📁 Project layout

```text
muopt/
├── src/main/java/com/qqmu/muopt/
│   ├── config/          # auth gateway, global exception handling, legacy DB migration
│   ├── controller/      # REST endpoints (optimize / scan / convert / datasource / AI / update)
│   ├── service/         # index analysis, dialect conversion, execution plan, job management
│   │   ├── convert/     # xinchuang conversion scan & in-place replace
│   │   └── job/         # generic background job framework (progress / cancel / retention)
│   └── util/            # charset detection, source-file IO, index DDL generation
├── src/main/resources/
│   ├── application.yml  # port, bind address, H2 config store, AI settings
│   └── static/          # pure HTML frontend (Vue 3 + Element Plus CDN)
├── src/test/java/       # 45 unit tests
├── deploy/k8s/          # Kubernetes manifests & deployment guide
├── Dockerfile           # multi-stage build (Maven → JRE)
├── docker-compose.yml   # single-host Compose deployment
└── pom.xml
```

## 📚 Docs & versions

- [Changelog](CHANGELOG.md): complete release history from v1.0.0 to v1.1.1
- [Kubernetes deployment guide](deploy/k8s/README.md)
- [Contributing guide](CONTRIBUTING.md)
- Website: <https://muopt.qqmu.com>
- GitHub Releases: <https://github.com/vfaner/muopt/releases>
- Gitee Releases: <https://gitee.com/super_rgh/muopt/releases>

## 📝 Notes

1. **Accounts & security**: 5 consecutive login failures lock the account for 30 minutes; sessions are HttpSession-based; passwords can be changed in the profile page. The app binds `127.0.0.1` by default — add gateway-level auth before exposing it to a LAN.
2. **Config persistence & encryption**: Any number of database connections and AI models can be saved, at most one of each enabled at a time (enforced in a server-side transaction); configs persist in `./data` across restarts. Passwords/API keys are encrypted at rest, never returned to the frontend, and leaving the field blank on edit keeps the stored value. Override the encryption secret via `APP_CRYPTO_PASSWORD` / `APP_CRYPTO_SALT`.
3. **Background jobs survive page switches**: Optimization and scans immediately return a job id and execute on a server thread; switching menus or refreshing the page resumes the running state automatically. Results are retained for 30 minutes (lost on server restart) and jobs can be cancelled at any time.
4. **AI in scan mode**: every SQL gets millisecond-level local rule analysis first; AI rewrites then run concurrently (default 8 in parallel, 120s overall deadline, 45s per-request cap). Items not finished by the deadline fall back to local deterministic rewrites with a timeout note. Tune via `APP_AI_SCAN_CONCURRENCY` / `APP_AI_SCAN_TIMEOUT` / `APP_AI_SCAN_PER_REQUEST_TIMEOUT`.
5. **Automatic fallback when AI fails**: whether the model is missing, a request times out, the connection fails or the response is empty, the tool falls back to deterministic, semantics-preserving rewrites (implicit comma joins → ANSI `INNER JOIN ... ON`, non-aggregated HAVING predicates move to WHERE, `SELECT *` expands to concrete columns from metadata), tagged "rule rewrite" with every change listed; otherwise the original is kept with an explanation.
6. **Reasoning models & thinking chains**: AI rewriting/polishing disables reasoning models' thinking chains by default (`enable_thinking:false` etc.) so the whole Max Tokens budget goes to the SQL output — preventing long-SQL truncation and slow timeouts; the switch can be turned off per model in the AI configuration dialog for deep-thinking scenarios.
7. **AI networking and proxies**: connect timeouts (unreachable host, typical on corporate networks) and response timeouts (busy model, wrong Base URL / model name; Volcengine Ark requires an endpoint ID `ep-xxxx`) produce distinct messages. Set `HTTPS_PROXY` (or `APP_AI_PROXY`) and restart if outbound traffic requires a proxy; localhost endpoints always connect directly.
8. **Execution-plan safety**: PostgreSQL-family databases use `EXPLAIN` (without ANALYZE), so no write operations are actually executed.
9. **Writing back to source files**: the one-click replace in scan optimization/conversion always creates `.bak` backups; source files are read/written in their original charset (UTF-8 / GBK). Still, prefer running under version control and reviewing diffs before replacing.
10. **Adjustable thresholds**: an execution-plan cost ≥10000 is considered high before suggesting an index; an estimated scan of ≤500 rows hints no index is needed (thresholds adjustable in `ExplainService`).
11. **Container deployments**: the container listens on `0.0.0.0`; expose access control via port mapping / Ingress. In-app online self-update is unavailable behind an Ingress (localhost Host only) — upgrade by publishing a new image instead.

## 🤝 Contributing

Issues, PRs and feature requests are welcome:

1. Fork the repo and create a branch (`feat/xxx`, `fix/xxx`);
2. Run `mvn test` before submitting and make sure everything passes;
3. Describe the background, changes and verification in the PR.

For security issues, please report privately via the contact details below rather than opening a public issue.

## 📞 Contact

Questions, feature requests and feedback are all welcome:

| Channel | Account |
|---------|---------|
| QQ | 817094 |
| QQ | 2912167928 |
| QQ Group | 426669837 |
| WeChat | qqmu66 |

Issues are welcome on GitHub / Gitee:

- GitHub: https://github.com/vfaner/muopt
- Gitee: https://gitee.com/super_rgh/muopt

## ☕ Donation Support

If this project helps you, feel free to buy me a coffee ❤️ (the in-app "Donation Support" menu switches between WeChat / Alipay / QQ QR codes).

## ⭐ Star Support

If you find it useful, please give the project a **[Star](https://github.com/vfaner/muopt)** — it's the greatest encouragement for the author!

## 📄 License

This project is licensed under the [Apache License 2.0](LICENSE). Keep the copyright notice, LICENSE and NOTICE when redistributing. Releases up to v1.1.1 remain under the MIT License.
