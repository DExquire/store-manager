# Store Manager

Управление сетью магазинов/филиалов: CRUD, статусы (open/closed/remodeling), штат, выручка, разбивка по городам.

**Стек:** Vue 3 · TypeScript · Pinia · Vite (frontend) + Java 17 · Spring Boot 3.3 · Spring Data JPA · H2 (backend) · REST.

## Запуск

Нужны **JDK 17+**, **Node 18+** и **Maven** (или открой `backend` в IntelliJ IDEA — он подтянет Maven сам). Открой два терминала.

### 1. Backend (Spring Boot, порт 8083)
```bash
cd store-manager/backend
mvn spring-boot:run
```
REST API: http://localhost:8083/api/stores
H2-консоль: http://localhost:8083/h2-console

### 2. Frontend (Vite dev-server, порт 5175)
```bash
cd store-manager/frontend
npm install
npm run dev
```
Открой http://localhost:5175 — Vite проксирует `/api` на бэкенд (8083).

## Сборка production
```bash
cd backend  && mvn clean package     # jar в target/
cd frontend && npm run build         # статика в dist/
```
