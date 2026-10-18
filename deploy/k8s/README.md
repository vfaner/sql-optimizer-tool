# MuOpt Kubernetes 部署

本目录提供一套可直接套用的清单：`Namespace + PVC + Deployment + Service + Ingress`。

> **单副本约束**：MuOpt 使用内嵌 H2 文件库保存账号、数据源与 AI 配置，同一时刻只允许一个写进程。
> Deployment 因此固定 `replicas: 1` 且使用 `Recreate` 策略，**请勿改成滚动更新或多副本**，
> 否则多个 Pod 同时写同一个 PVC 会导致配置库损坏。

## 1. 准备镜像

在项目根目录构建：

```bash
docker build -t muopt:1.1.1 .
```

集群需要能拉到镜像，按环境选择一种方式：

```bash
# 方式 A：推到私有/公共镜像仓库，并把 deployment.yaml 的 image 改成实际地址
docker tag muopt:1.1.1 registry.example.com/muopt:1.1.1
docker push registry.example.com/muopt:1.1.1

# 方式 B：kind / minikube 本地加载
kind load docker-image muopt:1.1.1
# 或
minikube image load muopt:1.1.1
```

## 2. 创建 Secret

`APP_CRYPTO_PASSWORD` / `APP_CRYPTO_SALT` 用于加密数据库密码与 AI API Key。
部署后修改会导致历史配置无法解密，请妥善备份。

```bash
cp deploy/k8s/secret.example.yaml deploy/k8s/secret.yaml
# 编辑 secret.yaml，把两个占位值替换为强随机串
kubectl apply -f deploy/k8s/secret.yaml
```

## 3. 部署

```bash
# 按需先改 ingress.yaml 的域名 / IngressClass
kubectl apply -k deploy/k8s

# 查看状态
kubectl -n muopt get pods,pvc,svc,ingress
kubectl -n muopt logs -f deploy/muopt
```

未配置 Ingress 时可本地验证：

```bash
kubectl -n muopt port-forward svc/muopt 8080:8080
# 浏览器打开 http://localhost:8080
```

## 4. 访问与安全

- 应用在容器内监听 `0.0.0.0:8080`，只通过 ClusterIP Service 暴露；对外请走 Ingress，
  并按需在网关层加认证（MuOpt 自带账号体系，但公网暴露仍建议叠加网关鉴权）。
- 应用内「在线自更新」仅允许回环 Host 访问，经 Ingress 会返回 403；容器化环境请通过
  更新镜像滚动发布，而不是使用应用内自更新。

## 5. 升级

```bash
docker build -t registry.example.com/muopt:1.1.2 .
docker push registry.example.com/muopt:1.1.2
kubectl -n muopt set image deploy/muopt muopt=registry.example.com/muopt:1.1.2
kubectl -n muopt rollout status deploy/muopt
```

升级前建议备份 PVC（见下节）。`Recreate` 策略会先停旧 Pod 再起新 Pod，期间服务短暂中断。

## 6. 数据备份与恢复

所有配置都在 PVC `muopt-data` 的 `/app/data` 下（H2 文件库）。备份示例：

```bash
# 备份：把 PVC 内容打包到本地
kubectl -n muopt exec deploy/muopt -- tar czf - -C /app/data . > muopt-data-$(date +%F).tar.gz

# 恢复：先停应用，起一个挂载同一 PVC 的临时 Pod
kubectl -n muopt scale deploy/muopt --replicas=0
kubectl -n muopt apply -f - <<'EOF'
apiVersion: v1
kind: Pod
metadata:
  name: muopt-restore
spec:
  containers:
    - name: restore
      image: alpine:3.20
      command: ["sleep", "3600"]
      volumeMounts:
        - name: data
          mountPath: /data
  volumes:
    - name: data
      persistentVolumeClaim:
        claimName: muopt-data
EOF

kubectl -n muopt cp muopt-data-2026-10-18.tar.gz muopt-restore:/tmp/backup.tar.gz
kubectl -n muopt exec muopt-restore -- sh -c 'rm -rf /data/* && tar xzf /tmp/backup.tar.gz -C /data'
kubectl -n muopt delete pod muopt-restore
kubectl -n muopt scale deploy/muopt --replicas=1
```

也可直接使用集群的 VolumeSnapshot 能力对 PVC 做快照。

## 7. 配置项

| 环境变量 | 默认值 | 说明 |
|----------|--------|------|
| `APP_DATA_DIR` | `/app/data` | H2 配置库目录，必须指向持久卷 |
| `APP_CRYPTO_PASSWORD` | 内置默认值 | 配置加密口令，**生产必须覆盖且长期保持不变** |
| `APP_CRYPTO_SALT` | 内置默认值 | 配置加密盐值，同上 |
| `SERVER_ADDRESS` | `0.0.0.0` | 容器内监听地址 |
| `SERVER_PORT` | `8080` | 服务端口 |
| `JAVA_OPTS` | `-XX:MaxRAMPercentage=75 -Dfile.encoding=UTF-8` | JVM 参数 |
| `APP_AI_SCAN_CONCURRENCY` | `8` | 扫描优化 AI 并发度 |
| `APP_AI_SCAN_TIMEOUT` | `120` | 扫描优化 AI 总时限（秒） |
| `APP_AI_SCAN_PER_REQUEST_TIMEOUT` | `45` | 单次 AI 请求超时（秒） |
| `APP_AI_PROXY` | 空 | 访问 AI 端点的 HTTP 代理 |

更多说明见项目根目录 [README.md](../../README.md)。
