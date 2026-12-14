# 抖音云部署：一个镜像同时提供管理后台静态页面和 /api 后端。
# 数据库/Redis 使用抖音云注入的环境变量，不需要公网访问。

FROM node:20-alpine AS frontend
WORKDIR /opt/admin
COPY admin/package.json admin/package-lock.json ./
RUN npm ci --no-audit --no-fund
COPY admin/ ./
RUN npm run build

FROM maven:3.9-eclipse-temurin-17 AS backend
WORKDIR /opt/build
COPY backend/settings.xml ./settings.xml
COPY backend/pom.xml ./pom.xml
COPY backend/src ./src
# 把前端产物塞进 jar 的 static 目录，由 Spring Boot 一并提供
COPY --from=frontend /opt/admin/dist ./src/main/resources/static/
RUN mvn -B -s settings.xml -f pom.xml clean package -DskipTests

FROM eclipse-temurin:17-jre
WORKDIR /opt/application
COPY --from=backend /opt/build/target/douyin-pk-admin-0.0.1-SNAPSHOT.jar ./app.jar
EXPOSE 8080
ENV SERVER_PORT=8080
CMD ["java", "-jar", "app.jar"]
