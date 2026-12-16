# syntax=docker/dockerfile:1

# ---------- 1. aşama: derleme ----------
FROM node:20-alpine AS build
WORKDIR /app

COPY package.json package-lock.json ./
RUN npm ci

COPY . .
# Boş BASE_URL → istekler göreli (/api/...) gider, Nginx backend'e yönlendirir
ARG VITE_BASE_URL=""
ENV VITE_BASE_URL=${VITE_BASE_URL}
RUN npm run build

# ---------- 2. aşama: Nginx ile servis ----------
FROM nginx:1.27-alpine
COPY nginx.conf /etc/nginx/conf.d/default.conf
COPY --from=build /app/dist /usr/share/nginx/html
EXPOSE 80
