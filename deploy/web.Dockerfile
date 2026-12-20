# 前端镜像（求职者端 / 管理端通用）：Node 构建 -> Nginx 托管 + 反代 /api
# 构建上下文为仓库根目录
ARG APP_DIR=web-seeker
ARG NGINX_CONF=deploy/nginx-seeker.conf

FROM node:20-alpine AS build
ARG APP_DIR
WORKDIR /src
COPY ${APP_DIR}/package.json ${APP_DIR}/package-lock.json ./
RUN npm ci --no-audit --no-fund
COPY ${APP_DIR}/ ./
RUN npm run build

FROM nginx:alpine
ARG NGINX_CONF
COPY ${NGINX_CONF} /etc/nginx/conf.d/default.conf
COPY --from=build /src/dist /usr/share/nginx/html
EXPOSE 80