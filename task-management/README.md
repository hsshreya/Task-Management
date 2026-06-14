# Microservices Task Management System

Production-pattern microservices — separate Auth, Task, Notification, and File-storage services, containerised with Docker and deployable to AWS ECS.

---

## Architecture

```
                    ┌─────────────────┐
                    │  React Frontend  │
                    │  (TypeScript)    │
                    └────────┬────────┘
                             │ HTTPS
                    ┌────────▼────────┐
                    │  API Gateway    │  ← JWT validation
                    │  :8080          │    Rate limiting
                    └───┬──┬──┬───────┘    Routing
                        │  │  │
           ┌────────────┘  │  └──────────────┐
           │               │                 │
  ┌────────▼──────┐ ┌──────▼──────┐ ┌───────▼───────┐
  │ Auth Service  │ │Task Service │ │ File Service  │
  │ :8082         │ │ :8081       │ │ :8083         │
  └────────┬──────┘ └──────┬──────┘ └───────┬───────┘
           │               │                 │
  ┌────────▼──────┐ ┌──────▼──────┐  local disk / S3
  │  users_db     │ │  tasks_db   │
  │ (PostgreSQL)  │ │ (PostgreSQL)│
  └───────────────┘ └──────┬──────┘
                            │ RabbitMQ
                    ┌───────▼───────┐
                    │Notification   │  ← Async email
                    │Service :8084  │    via MailHog
                    └───────────────┘
```

## Quick Start

### Prerequisites
- Docker & Docker Compose

### Run everything
```bash
docker-compose up --build
```

| Service | URL |
|---------|-----|
| Frontend | http://localhost:5175 |
| API Gateway | http://localhost:8080 |
| RabbitMQ Console | http://localhost:15672 (guest/guest) |
| MailHog (captured emails) | http://localhost:8025 |

### Local development (no Docker)
```bash
# Start infrastructure only
docker-compose up -d tasks-db users-db rabbitmq mailhog

# Each service in its own terminal
cd services/auth-service  && ./mvnw spring-boot:run
cd services/task-service  && ./mvnw spring-boot:run
cd services/file-service  && ./mvnw spring-boot:run
cd services/notification-service && ./mvnw spring-boot:run
cd services/api-gateway   && ./mvnw spring-boot:run
cd frontend && npm install && npm run dev    # http://localhost:5173
```

## Demo Credentials
| Email | Password | Role |
|-------|----------|------|
| alice@example.com | password | ADMIN |
| bob@example.com | password | USER |
| carol@example.com | password | USER |

## Run Tests
```bash
# All services
./scripts/test-all.sh

# Individual
cd services/auth-service && ./mvnw test
cd services/task-service && ./mvnw test
cd frontend && npm test
```

## Design Decisions

**Database per service** — `tasks_db` and `users_db` are completely separate PostgreSQL instances. No cross-service joins. Each can scale and deploy independently.

**HS256 JWT (shared secret)** — Simple and sufficient at this scale. For production, upgrade to RS256: Auth Service signs with private key, other services verify with public key only.

**Async notifications via RabbitMQ** — Task operations (create, assign, status change) publish events to a queue. The Notification Service consumes them and sends email. Task endpoints never block on email delivery.

**Local file storage in dev, S3 in prod** — File Service uses local disk by default (`FILE_STORAGE_MODE=local`). Set `FILE_STORAGE_MODE=s3` with `AWS_*` env vars to switch to S3 presigned URLs.

## Tech Stack

| Layer | Technology |
|-------|-----------|
| Frontend | React 18, TypeScript, Redux Toolkit |
| Services | Java 17, Spring Boot 3 (×5 services) |
| Messaging | RabbitMQ (async notifications) |
| Database | PostgreSQL (per-service isolation) |
| File Storage | Local disk (dev) / AWS S3 (prod) |
| Auth | JWT HS256, Spring Security |
| Containers | Docker, Docker Compose |
| Testing | JUnit 5, Mockito, Vitest, Testing Library |

---
**Shreya H S** — Full Stack Software Engineer, London
[LinkedIn](https://linkedin.com/in/shreya-hs) · [GitHub](https://github.com/Shreesha812)
