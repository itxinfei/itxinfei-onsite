FROM node:24.16.0-alpine AS builder
RUN npm config set registry https://registry.npmmirror.com/
RUN npm i -g corepack pnpm
WORKDIR /app
COPY . /app
RUN pnpm install --frozen-lockfile
RUN pnpm run init-baseFiles
RUN pnpm run build:h5:prod
RUN echo "Builder Success"

FROM nginx:1.30.8-alpine
# 去掉镜像自带的默认欢迎页，否则访问 / 会落到它而不是 /h5/
RUN rm -f /usr/share/nginx/html/index.html /usr/share/nginx/html/50x.html
# 配置 nginx
COPY --from=builder /app/dist/build/h5 /usr/share/nginx/html/h5
COPY --from=builder /app/nginx.conf /etc/nginx/nginx.conf
EXPOSE 8080
# 启动 Nginx
CMD ["nginx", "-g", "daemon off;"]
