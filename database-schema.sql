-- ============================================================
-- Codex Platform - Database Schema
-- ============================================================

-- ─── Auth DB ─────────────────────────────────────────────────
\c authdb;

CREATE EXTENSION IF NOT EXISTS "uuid-ossp";

CREATE TABLE IF NOT EXISTS users (
    id          UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    username    VARCHAR(50)  UNIQUE NOT NULL,
    email       VARCHAR(100) UNIQUE NOT NULL,
    password    VARCHAR(255) NOT NULL,
    role        VARCHAR(20)  NOT NULL DEFAULT 'USER' CHECK (role IN ('USER','ADMIN')),
    enabled     BOOLEAN      NOT NULL DEFAULT TRUE,
    created_at  TIMESTAMP    NOT NULL DEFAULT NOW(),
    updated_at  TIMESTAMP    NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_users_username ON users(username);
CREATE INDEX idx_users_email    ON users(email);

-- ─── Submission DB ────────────────────────────────────────────
\c submissiondb;

CREATE EXTENSION IF NOT EXISTS "uuid-ossp";

CREATE TABLE IF NOT EXISTS submissions (
    id           UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    user_id      VARCHAR(36)  NOT NULL,
    language     VARCHAR(20)  NOT NULL CHECK (language IN ('JAVA','PYTHON','CPP')),
    source_code  TEXT         NOT NULL,
    stdin        TEXT,
    status       VARCHAR(20)  NOT NULL DEFAULT 'PENDING'
                     CHECK (status IN ('PENDING','QUEUED','RUNNING','COMPLETED','FAILED','TIMEOUT')),
    submitted_at TIMESTAMP    NOT NULL DEFAULT NOW(),
    updated_at   TIMESTAMP    NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_submissions_user_id     ON submissions(user_id);
CREATE INDEX idx_submissions_status      ON submissions(status);
CREATE INDEX idx_submissions_submitted_at ON submissions(submitted_at DESC);

-- ─── Result DB ───────────────────────────────────────────────
\c resultdb;

CREATE EXTENSION IF NOT EXISTS "uuid-ossp";

CREATE TABLE IF NOT EXISTS execution_results (
    submission_id    UUID         PRIMARY KEY,
    user_id          VARCHAR(36)  NOT NULL,
    status           VARCHAR(20)  NOT NULL,
    stdout           TEXT,
    stderr           TEXT,
    execution_time_ms BIGINT      NOT NULL DEFAULT 0,
    memory_used_kb   BIGINT       NOT NULL DEFAULT 0,
    exit_code        INTEGER      NOT NULL DEFAULT 0,
    created_at       TIMESTAMP    NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_results_user_id ON execution_results(user_id);
CREATE INDEX idx_results_status  ON execution_results(status);
