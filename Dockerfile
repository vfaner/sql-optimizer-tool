# ══════════════════════════════════════════════════════════════════
# MuOpt 沐优 —— 多阶段构建
#
#   docker build -t muopt:1.1.1 .
#   docker run -d -p 8080:8080 -v muopt-data:/app/data muopt:1.1.1
#
# 构建阶段用 Maven 现场打包（依赖走 BuildKit 缓存），运行阶段只保留
# JRE 与 fat jar。容器内默认以非 root 用户（10001）运行，仅监听 0.0.0.0
# 的 8080 端口，数据与日志分别落在 /app/data、/app/logs。
# ══════════════════════════════════════════════════════════════════

# ---------- 构建阶段 ----------
# 构建阶段固定在构建机原生架构上跑（$BUILDPLATFORM），多架构发布时不必在
# QEMU 模拟的 arm64 里再跑一遍 Maven；jar 是平台无关的字节码，运行阶段才分架构。
FROM --platform=$BUILDPLATFORM maven:3.9-eclipse-temurin-17 AS build
WORKDIR /build

COPY pom.xml ./
COPY src ./src

# --mount=type=cache 让 Maven 本地仓库跨构建复用，源码改动不会重新下载依赖
RUN --mount=type=cache,target=/root/.m2 \
    mvn -B -Dmaven.test.skip=true clean package

# ---------- 运行阶段 ----------
FROM eclipse-temurin:17-jre-jammy

# curl 仅用于 HEALTHCHECK；同时创建固定 UID/GID 的非 root 运行用户
RUN apt-get update \
    && apt-get install -y --no-install-recommends curl \
    && rm -rf /var/lib/apt/lists/* \
    && groupadd -g 10001 muopt \
    && useradd -u 10001 -g 10001 -s /usr/sbin/nologin -M muopt

WORKDIR /app
COPY --from=build /build/target/muopt.jar /app/muopt.jar
RUN mkdir -p /app/data /app/logs && chown -R 10001:10001 /app

# 容器内必须监听 0.0.0.0 才能被端口映射/Service 访问；
# 对外暴露的访问控制请交给 Docker 网络策略或 Ingress 网关。
ENV TZ=Asia/Shanghai \
    JAVA_OPTS="-XX:MaxRAMPercentage=75 -Dfile.encoding=UTF-8" \
    APP_DATA_DIR=/app/data \
    SERVER_ADDRESS=0.0.0.0

EXPOSE 8080
USER 10001:10001
VOLUME ["/app/data", "/app/logs"]

HEALTHCHECK --interval=30s --timeout=5s --start-period=60s --retries=3 \
    CMD curl -fsS http://127.0.0.1:8080/login.html >/dev/null || exit 1

# 允许在 docker run 时追加 Spring Boot 参数，如 --server.port=9090
ENTRYPOINT ["sh", "-c", "exec java $JAVA_OPTS -jar /app/muopt.jar \"$@\"", "--"]
