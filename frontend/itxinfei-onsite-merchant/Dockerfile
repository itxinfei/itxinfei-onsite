# 商户端 PC（Vue3 + Vite + Element Plus）→ nginx 静态站
# 构建上下文 = frontend/itxinfei-onsite-merchant
FROM node:24.16.0-alpine AS builder
RUN npm config set registry https://registry.npmmirror.com/ \
 && npm i -g corepack pnpm
WORKDIR /app
COPY . /app
RUN pnpm install --frozen-lockfile
# build-only = vite build（type-check 由 CI 门禁单独把关，镜像构建不再重复卡一次）
RUN pnpm run build-only

FROM nginx:1.30.8-alpine
COPY --from=builder /app/dist /usr/share/nginx/html
COPY nginx.conf /etc/nginx/nginx.conf
EXPOSE 8080
CMD ["nginx", "-g", "daemon off;"]
