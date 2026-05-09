# System Architecture — Mermaid Diagrams

## 1. High-Level System Architecture

```mermaid
graph TB
    Client([👤 Client])

    subgraph Gateway Layer
        GW[API Gateway :8080\nJWT Validation\nRouting + CORS]
    end

    subgraph Service Discovery
        EUR[Eureka Server :8761]
        CFG[Config Server :8888]
    end

    subgraph Business Services
        AUTH[Auth Service :8081\nJWT Issue\nUser Management]
        SUB[Submission Service :8082\nCode Intake\nValidation]
        EXEC[Execution Service :8083\nDocker Runner\nKafka Consumer]
        RES[Result Service :8084\nResult Store\nResult API]
    end

    subgraph Message Broker
        KAFKA[(Apache Kafka\ncode-execution-requests\ncode-execution-results)]
    end

    subgraph Data Stores
        PG_AUTH[(PostgreSQL\nauthdb)]
        PG_SUB[(PostgreSQL\nsubmissiondb)]
        PG_RES[(PostgreSQL\nresultdb)]
        REDIS[(Redis\nCache + Tokens)]
    end

    subgraph Sandbox Layer
        DOCK[Docker Daemon]
        JC[Java Container\nJDK 17]
        PC[Python Container\n3.11]
        CC[C++ Container\nGCC 13]
    end

    subgraph Observability
        PROM[Prometheus :9090]
        GRAF[Grafana :3000]
        ZIP[Zipkin :9411]
    end

    Client --> GW
    GW --> AUTH
    GW --> SUB
    GW --> RES
    AUTH --> PG_AUTH
    AUTH --> REDIS
    SUB --> PG_SUB
    SUB --> KAFKA
    KAFKA --> EXEC
    EXEC --> DOCK
    DOCK --> JC & PC & CC
    EXEC --> KAFKA
    KAFKA --> RES
    RES --> PG_RES
    RES --> REDIS
    GW & AUTH & SUB & EXEC & RES --> PROM
    PROM --> GRAF
    GW & AUTH & SUB & EXEC & RES --> ZIP
    EUR -.registers/discovers.-> GW & AUTH & SUB & EXEC & RES
    CFG -.provides config.-> GW & AUTH & SUB & EXEC & RES
```

## 2. Code Submission Flow

```mermaid
sequenceDiagram
    participant C as Client
    participant GW as API Gateway
    participant SS as Submission Service
    participant K as Kafka
    participant ES as Execution Service
    participant D as Docker
    participant RS as Result Service
    participant DB as PostgreSQL

    C->>GW: POST /api/submissions/submissions\n{language, code, stdin}
    GW->>GW: Validate JWT
    GW->>SS: Forward + X-User-Id header
    SS->>DB: Save submission (status=QUEUED)
    SS->>K: Publish to code-execution-requests
    SS-->>C: 201 {submissionId, status=QUEUED}

    K->>ES: Consume ExecutionMessage
    ES->>D: docker run --rm --network=none\n--memory=256m --cpu-quota=50000\ncodex-java-sandbox java Main
    D-->>ES: stdout, stderr, exitCode
    ES->>K: Publish to code-execution-results

    K->>RS: Consume ExecutionResult
    RS->>DB: Save result
    RS->>RS: Evict Redis cache

    C->>GW: GET /api/results/results/{submissionId}
    GW->>RS: Forward
    RS->>DB: Fetch result
    RS-->>C: 200 {status, stdout, stderr, timems, memorykb}
```

## 3. Docker Sandbox Security Layers

```mermaid
graph LR
    subgraph Host Machine
        subgraph Docker Engine
            subgraph "Sandbox Container (per submission)"
                FS[Read-Only\nFilesystem]
                NET[--network none\nNo Internet]
                MEM[--memory 256m\nOOM Kill]
                CPU[--cpu-quota 50000\n50% CPU Max]
                PID[--pids-limit 50\nNo Fork Bomb]
                CAP[--cap-drop ALL\nNo Capabilities]
                USR[sandbox user\nNon-root]
                TO[timeout 10s\nKill on Hang]
            end
        end
        SOCK[/var/run/docker.sock\nExecution Service only]
    end
```

## 4. JWT Authentication Flow

```mermaid
sequenceDiagram
    participant C as Client
    participant GW as API Gateway
    participant AS as Auth Service
    participant DS as Downstream Service

    C->>GW: POST /api/auth/auth/login {user, pass}
    GW->>AS: Forward (no JWT check for /auth/**)
    AS->>AS: Validate credentials\nBCrypt verify
    AS-->>C: {accessToken, refreshToken, expiresIn}

    C->>GW: GET /api/submissions/ Bearer <token>
    GW->>GW: Parse JWT\nValidate signature\nCheck expiry
    GW->>DS: Forward + X-User-Id: uuid\n         + X-User-Role: USER
    DS-->>C: 200 Response
```
