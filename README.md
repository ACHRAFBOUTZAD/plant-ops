<div align="center">

# Plant Ops — Real-Time Industrial Operations Platform

**Live station tracking · Order progress · Throughput & cycle-time analytics · Alerts · Historical KPIs**

![Next.js](https://img.shields.io/badge/Next.js%2016-000000?logo=nextdotjs&logoColor=white)
![Spring Boot](https://img.shields.io/badge/Spring%20Boot%204-6DB33F?logo=springboot&logoColor=white)
![Java](https://img.shields.io/badge/Java%2021-ED8B00?logo=openjdk&logoColor=white)
![Kafka](https://img.shields.io/badge/Apache%20Kafka-231F20?logo=apachekafka&logoColor=white)
![PostgreSQL](https://img.shields.io/badge/PostgreSQL%2016-4169E1?logo=postgresql&logoColor=white)
![Docker](https://img.shields.io/badge/Docker-2496ED?logo=docker&logoColor=white)
![CI](https://img.shields.io/badge/CI%2FCD-GitHub%20Actions-2088FF?logo=githubactions&logoColor=white)

*A factory control room in the browser — every cycle, status change and alert streams from Kafka to the dashboard in real time.*

</div>

---

## Table of Contents

- [Overview](#overview)
- [Architecture](#architecture)
- [Features](#features)
- [Quick Start](#quick-start)
- [Local Development](#local-development)
- [API Reference](#api-reference)
- [WebSocket Topics](#websocket-topics)
- [Testing](#testing)
- [Observability & Operations](#observability--operations)
- [CI/CD](#cicd)
- [Configuration](#configuration)
- [Project Structure](#project-structure)

---

## Overview

Plant Ops monitors a production line end to end. Station events (production cycles, status changes, order starts/completions) are published to **Apache Kafka**, consumed by a **Spring Boot** backend that persists them to **PostgreSQL**, applies alert rules, and pushes live updates over **STOMP WebSockets** to a **Next.js** dashboard.

A built-in plant simulator emits realistic events through the full pipeline, so the platform runs out of the box — swap it off with one environment variable when connecting real equipment.

## Architecture

```mermaid
flowchart LR
    SIM["Plant Simulator<br/>(or real PLCs)"] -->|produce| K[("Kafka<br/>station-events")]
    K -->|consume| BE["Spring Boot 4<br/>Backend"]
    BE <-->|JPA| PG[("PostgreSQL 16")]
    BE -->|"STOMP WebSocket /ws"| FE["Next.js 16<br/>Dashboard"]
    BE -->|"REST /api/*"| FE
    BE -->|"Actuator /actuator/*"| OPS["Health · Metrics · Prometheus"]
```

**Event flow** — events are keyed by station code, so each station's events stay ordered within a Kafka partition. The consumer persists every event, updates station and order state, evaluates alert rules, and broadcasts deltas to WebSocket subscribers. A scheduled job snapshots KPIs every minute to build the historical series.

## Features

| Area | What you get |
| --- | --- |
| **Live overview** | KPI strip (throughput, avg cycle time, running stations, active orders, open alerts), station grid with live status, scrollable real-time event feed |
| **Order tracking** | Order list with live progress bars and current station, order creation with validation and duplicate detection |
| **Analytics** | Throughput and cycle-time history charts (6h / 24h / 72h), per-station cycle-time comparison |
| **Alerts** | Automatic rules — station `DOWN` → critical, slow cycle → warning — with live delivery and acknowledge workflow |
| **Historical KPIs** | Minute-by-minute snapshots persisted to PostgreSQL and queryable over REST |
| **Simulator** | Realistic event generator driving the entire Kafka → DB → WebSocket pipeline |
| **Operations** | Actuator health/metrics/Prometheus, Docker healthchecks, structured logging, automated tests, CI/CD |

## Quick Start

The only prerequisite is **Docker**.

```bash
git clone <repo-url>
cd dashboard-monitoring
docker compose up --build
```

| Service | URL |
| --- | --- |
| 🖥️ Dashboard | http://localhost:3001 |
| 🔌 REST API | http://localhost:8081/api/stations |
| ❤️ Health | http://localhost:8081/actuator/health |
| 📨 Kafka (external listener) | `localhost:29092` |
| 🗄️ PostgreSQL | `localhost:5433` — `industrial` / `industrial` |

> [!NOTE]
> Host ports **3001 / 8081 / 5433** are used to avoid clashing with commonly-occupied 3000 / 8080 / 5432. Inside the compose network the services use their standard ports.

Stop everything with `docker compose down` (add `-v` to also wipe the database).

## Local Development

Run only the infrastructure in Docker and the apps natively for fast feedback:

```bash
docker compose up postgres kafka
```

**Backend** (Java 21) — point Kafka at the external listener:

```bash
cd backend
KAFKA_BOOTSTRAP_SERVERS=localhost:29092 DB_URL=jdbc:postgresql://localhost:5433/industrial_ops ./mvnw spring-boot:run
```

**Frontend** (Node 22):

```bash
cd frontend
npm install
npm run dev
```

## API Reference

| Method | Endpoint | Description |
| --- | --- | --- |
| `GET` | `/api/stations` | All stations with live status and last cycle time |
| `GET` | `/api/orders` | Production orders, newest first |
| `POST` | `/api/orders` | Create an order — `{ orderNumber, product, quantity }` |
| `GET` | `/api/alerts?openOnly=true` | Alerts (all, or open only) |
| `POST` | `/api/alerts/{id}/ack` | Acknowledge an alert |
| `GET` | `/api/kpis/summary` | Current KPI summary |
| `GET` | `/api/kpis/history?hours=24` | Persisted KPI snapshots |
| `GET` | `/api/analytics/cycle-times?hours=24` | Avg cycle time and cycle count per station |
| `GET` | `/api/analytics/events/recent` | Last 50 station events |

## WebSocket Topics

Connect with STOMP to `ws://localhost:8081/ws`, then subscribe to:

| Topic | Payload |
| --- | --- |
| `/topic/stations` | Station after every state change |
| `/topic/orders` | Order after progress/status updates |
| `/topic/events` | Every station event as it is consumed |
| `/topic/alerts` | Newly raised alerts |
| `/topic/kpis` | KPI summary, refreshed every minute |

## Testing

```bash
cd backend
./mvnw test
```

11 tests cover:

- **Event processing** — station/order updates, order completion, alert rules (down → critical, slow cycle → warning), unknown-station handling
- **KPI aggregation** — summary composition from repository counts
- **Orders API** — listing, creation, validation errors, duplicate rejection (MockMvc)
- **Context load** — full application context on H2 under the `test` profile (no infrastructure needed)

## Observability & Operations

- **Health checks** — Spring Actuator (`/actuator/health`, `/actuator/metrics`, `/actuator/prometheus`) plus Docker healthchecks on PostgreSQL, Kafka and the backend container.
- **Logging** — structured console logs with per-package levels (`com.industrial.ops` at INFO, Kafka client noise capped at WARN).
- **Resilience** — the dashboard reconnects its WebSocket automatically and shows the live-feed connection state in the header.

## CI/CD

`.github/workflows/ci.yml` runs three jobs:

1. **Backend** — `mvnw verify` (build + all tests) with Maven caching
2. **Frontend** — `npm ci`, ESLint, production build with npm caching
3. **Docker** — on pushes to `main`, builds both images and publishes them to GitHub Container Registry as `ghcr.io/<repo>/backend` and `ghcr.io/<repo>/frontend` (tagged `latest` + commit SHA), with BuildKit layer caching

## Configuration

| Variable | Default | Purpose |
| --- | --- | --- |
| `DB_URL` | `jdbc:postgresql://localhost:5432/industrial_ops` | PostgreSQL JDBC URL |
| `DB_USER` / `DB_PASSWORD` | `industrial` / `industrial` | Database credentials |
| `KAFKA_BOOTSTRAP_SERVERS` | `localhost:9092` | Kafka brokers |
| `CORS_ALLOWED_ORIGINS` | `http://localhost:3000` | Allowed dashboard origins (comma-separated) |
| `SIMULATOR_ENABLED` | `true` | Toggle the built-in plant simulator |
| `NEXT_PUBLIC_API_URL` | `http://localhost:8080` | API base URL (baked at frontend build time) |
| `NEXT_PUBLIC_WS_URL` | `ws://localhost:8080/ws` | WebSocket URL (baked at frontend build time) |

Alert thresholds and scheduling intervals live in `backend/src/main/resources/application.yml` (`app.alerts.cycle-time-warning-ms`, `app.simulator.interval-ms`, `app.kpi.snapshot-interval-ms`).

## Project Structure

```
dashboard-monitoring/
├── backend/                        # Spring Boot 4 (Java 21)
│   └── src/main/java/com/industrial/ops/
│       ├── config/                 # Kafka topics, WebSocket/STOMP, CORS, data seeding
│       ├── domain/                 # JPA entities: Station, ProductionOrder, StationEvent, Alert, KpiSnapshot
│       ├── messaging/              # Kafka producer & consumer (station-events topic)
│       ├── repository/             # Spring Data repositories + aggregate queries
│       ├── service/                # Event processing, alert rules, KPIs, live broadcast, simulator
│       └── web/                    # REST controllers + DTOs
├── frontend/                       # Next.js 16 (App Router, TypeScript, Tailwind 4)
│   ├── app/                        # Pages: overview, orders, analytics, alerts
│   ├── components/                 # Shell, status indicators
│   └── lib/                        # API client, live-data provider (STOMP), types, formatters
├── docker-compose.yml              # PostgreSQL + Kafka (KRaft) + backend + frontend
└── .github/workflows/ci.yml       # Build, test, lint, Docker publish
```
