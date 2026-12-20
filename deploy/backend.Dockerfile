# 后端镜像：多阶段构建（Maven 打包 -> JRE 运行）
# 构建上下文为仓库根目录
FROM maven:3.9-eclipse-temurin-21 AS build
WORKDIR /build

COPY server/pom.xml ./
RUN mvn -B -q dependency:go-offline

COPY server/src ./src
RUN mvn -B -q -DskipTests package

FROM eclipse-temurin:21-jre
WORKDIR /app
COPY --from=build /build/target/zhimian-server-0.1.0.jar app.jar
EXPOSE 8080
ENV TZ=Asia/Shanghai
ENTRYPOINT ["java", "-jar", "app.jar"]