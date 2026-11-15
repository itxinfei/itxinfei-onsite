# dev/test 单机：编译与运行都在容器内，宿主机不需要 JDK / Maven
# 构建上下文 = 仓库根目录（由 compose 的 context: .. 指定）
# 使用阿里云 Maven 镜像（deploy/maven-settings.xml），避免容器内拉中央仓库超时
FROM maven:3.9-eclipse-temurin-25 AS builder
WORKDIR /build
COPY deploy/maven-settings.xml /root/.m2/settings.xml
COPY xfdj-server/ /build/
# 镜像只负责打包：跳过测试的编译与执行（-DskipTests 仍会编译测试类，
# 测试类里有并行会话在改的临时不一致代码，不该卡住出镜像）。测试门禁在 CI 阶段 3。
RUN mvn -B -q -Dmaven.test.skip=true package

FROM eclipse-temurin:25-jre
# 供 compose healthcheck 探测 /actuator/health
RUN apt-get update \
 && apt-get install -y --no-install-recommends curl \
 && rm -rf /var/lib/apt/lists/*
WORKDIR /app
COPY --from=builder /build/xfdj-bootstrap/target/xfdj-bootstrap-1.0.0-SNAPSHOT.jar /app/app.jar
ENV TZ=Asia/Shanghai
EXPOSE 8080
ENTRYPOINT ["sh", "-c", "exec java $JAVA_OPTS -jar /app/app.jar"]
