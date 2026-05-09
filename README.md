# 🚀 Codex — Distributed Code Execution Platform

A production-grade, microservices-based code execution platform (like HackerRank/LeetCode Judge) built with **Java 17**, **Spring Boot 3**, and **Spring Cloud**.

---

## 🏗️ Architecture Overview

```
Client ──► API Gateway (8080)
              │
    ┌─────────┼──────────────────────────────┐
    ▼         ▼                              ▼
Auth-Svc  Submission-Svc              Result-Svc
(8081)      (8082)                     (8084)
              │ Kafka                    ▲ Kafka
              ▼                         │
          Execution-Svc ────────────────┘
              (8083)
              │ Docker API
              ▼
    [Sandbox Containers]
    java/python/cpp isolated env
```

### Services

| Service | Port | Responsibility |
|---------|------|---------------|
| Eureka Server | 8761 | Service Discovery |
| Config Server | 8888 | Centralized Configuration |
| API Gateway | 8080 | JWT auth, routing, CORS |
| Auth Service | 8081 | Register/Login, JWT issuance |
| Submission Service | 8082 | Accept code, publish to Kafka |
| Execution Service | 8083 | Run code in Docker sandbox |
| Result Service | 8084 | Store & expose results |

---

## ⚡ Quick Start

### Prerequisites
- Docker 24+ and Docker Compose v2
- Java 17+ and Maven 3.8+ (to build)
- At least 8GB RAM

### Step 1 — Build Sandbox Images
```bash
cd docker
chmod +x build-sandboxes.sh
./build-sandboxes.sh
```

### Step 2 — Build All Services
```bash
cd ..  # project root
mvn clean package -DskipTests
```

### Step 3 — Launch
```bash
docker-compose up -d
```

### Step 4 — Verify
- Eureka Dashboard:   http://localhost:8761  (user: `eureka`, pass: `eureka-secret`)
- API Gateway:        http://localhost:8080
- Prometheus:         http://localhost:9090
- Grafana:            http://localhost:3000  (user: `admin`, pass: `grafana-admin`)
- Zipkin:             http://localhost:9411

---

## 🔒 Security Architecture

### JWT Flow
1. Client POSTs `/api/auth/auth/login` → gets `accessToken`
2. Client sends `Authorization: Bearer <token>` on all protected requests
3. API Gateway validates JWT and injects `X-User-Id` + `X-User-Role` headers
4. Downstream services trust these headers (internal network only)

### Sandbox Security
Every code execution runs inside a Docker container with:
- `--network none` — zero network access
- `--read-only` — read-only root filesystem
- `--memory 256m --memory-swap 256m` — hard memory cap
- `--cpu-quota 50000 --cpu-period 100000` — 50% CPU max
- `--pids-limit 50` — prevents fork bombs
- `--cap-drop ALL` — no Linux capabilities
- `--security-opt no-new-privileges:true`
- `timeout <N>` — kills after N seconds
- Non-root `sandbox` user inside container

---

## 📡 API Reference

### Auth
```
POST /api/auth/auth/register   – Register new user
POST /api/auth/auth/login      – Login, get JWT
```

### Submissions (JWT required)
```
POST /api/submissions/submissions          – Submit code
GET  /api/submissions/submissions          – List my submissions
GET  /api/submissions/submissions/{id}     – Get submission
```

### Results (JWT required)
```
GET  /api/results/results/{submissionId}   – Get execution result
```

### Example Submission Payload
```json
{
  "language": "PYTHON",
  "sourceCode": "n = int(input())\nprint(n * n)",
  "stdin": "7"
}
```

### Example Result Response
```json
{
  "submissionId": "uuid",
  "status": "COMPLETED",
  "stdout": "49\n",
  "stderr": "",
  "executionTimeMs": 82,
  "memoryUsedKb": 12400,
  "exitCode": 0
}
```

---

## 🧰 Tech Stack

| Layer | Technology |
|-------|-----------|
| Language | Java 17 |
| Framework | Spring Boot 3.2, Spring Cloud 2023 |
| Service Mesh | Eureka + Spring Cloud Gateway |
| Message Broker | Apache Kafka |
| Databases | PostgreSQL 15 (per service) |
| Cache | Redis 7 |
| Sandbox | Docker (per-request containers) |
| Observability | Prometheus + Grafana + Zipkin |
| Resilience | Resilience4j (Rate Limiter, Circuit Breaker) |
| Auth | JWT (JJWT 0.11) |

---

## 📊 Kafka Topics

| Topic | Producer | Consumer | Purpose |
|-------|----------|----------|---------|
| `code-execution-requests` | Submission Service | Execution Service | Code jobs |
| `code-execution-results` | Execution Service | Result Service | Results |

---

## 🔧 Configuration

All service configs live in `config-server/src/main/resources/configs/`.
Key values to change before production:

```yaml
jwt:
  secret: <strong-256-bit-secret>   # CHANGE THIS

spring:
  datasource:
    password: <strong-password>      # CHANGE THIS
  data:
    redis:
      password: <strong-password>    # CHANGE THIS
```

---

## 📁 Project Structure

```
code-execution-platform/
├── api-gateway/               Spring Cloud Gateway + JWT filter
├── auth-service/              JWT auth, user management
├── submission-service/        Code submission + Kafka producer
├── execution-service/         Docker sandbox executor + Kafka consumer
├── result-service/            Result storage + REST API
├── eureka-server/             Service discovery
├── config-server/             Centralized config
├── docker/
│   ├── sandbox-images/        Java/Python/C++ sandbox Dockerfiles
│   └── build-sandboxes.sh     Build script
├── monitoring/
│   └── prometheus.yml
├── postman/                   API collection
├── scripts/
│   └── init-db.sh             Multi-database init
├── database-schema.sql        Full SQL schema
└── docker-compose.yml
```

---

## 🏥 Health Checks

All services expose `/actuator/health`. The gateway, eureka, and config server expose additional endpoints.

---

## 📈 Scaling Tips

- Scale `execution-service` horizontally — each instance connects to Kafka consumer group and gets its own partition
- Kafka topic has 3 partitions → supports 3 parallel execution-service pods
- Redis caches result lookups to reduce DB load
- Rate limiter (`resilience4j`) on submission endpoint: 10 req/sec per instance
