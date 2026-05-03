FROM node:18-alpine AS builder

WORKDIR /build
COPY package*.json ./
RUN npm ci

COPY . .
RUN npm run build

FROM node:18-alpine

WORKDIR /app
COPY --from=builder /build/.next ./.next
COPY --from=builder /build/node_modules ./node_modules
COPY --from=builder /build/package*.json ./
COPY --from=builder /build/public ./public

EXPOSE 3000

ENV NEXT_PUBLIC_API_URL=http://backend:8080/api

CMD ["npm", "start"]
