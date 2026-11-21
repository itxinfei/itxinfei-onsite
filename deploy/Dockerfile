# xfdj 后台服务镜像：直接打包 ci.sh 阶段 2 产出的可执行 jar，不在镜像内重复 mvn package。
# （宿主机已有 JDK 25 + Maven；镜像内再跑一次既慢，又要把体积近 400MB 的 maven 基础镜像
#  拉进 VM，而本 VM 直连 Docker Hub 超时、只能走 mirror，拉取时间不可控。）
FROM eclipse-temurin:25-jre
# 供 compose healthcheck 探测 /actuator/health。
# 用 wget 而非 curl：eclipse-temurin:25-jre 是浮动 tag，base OS 会漂移（25.04 → 26.04），
# 新版 apt 源偶发缺 libcurl4t64 的依赖 libidn2-0，装 curl 会依赖冲突构建失败；
# wget 依赖更少，跨 Ubuntu 版本更稳。
RUN apt-get update \
 && apt-get install -y --no-install-recommends wget \
 && rm -rf /var/lib/apt/lists/*
WORKDIR /app
COPY xfdj-server/xfdj-bootstrap/target/xfdj-bootstrap-1.0.0-SNAPSHOT.jar /app/app.jar
ENV TZ=Asia/Shanghai
EXPOSE 8080
ENTRYPOINT ["java","-jar","/app/app.jar"]
