# Splunk + Spring Boot Demo

A demo application that sends structured logs from a Spring Boot application to Splunk using the **HTTP Event Collector (HEC)**. This project demonstrates log observability with Splunk for development and training purposes.

## Architecture

```
┌──────────────────┐      HEC (port 8088)      ┌──────────────┐
│  Spring Boot App │ ───────────────────────▶   │    Splunk    │
│  (port 8080)     │                            │  (port 8000) │
└──────────────────┘                            └──────────────┘
                                                     │
                                              Splunk Web UI
                                            (Search & Reporting)
```

- **Spring Boot App** sends structured logs to Splunk via HEC (HTTP Event Collector)
- **Splunk** ingests, indexes, and provides a search UI for the logs

---

## Prerequisites

| Requirement | Version |
|---|---|
| Docker | 20.10+ |
| Docker Compose | v2.0+ |
| macOS or Windows | (with Docker Desktop installed) |
| curl | (for testing endpoints) |

> **Note:** For Apple Silicon Macs (M1/M2/M3), the Splunk container uses `platform: linux/amd64` to ensure compatibility.

---

## Quick Start

### 1. Clone the Repository

```bash
git clone https://github.com/mguarinos/observability-demo.git
cd observability-demo/../splunk-spring-boot
```

### 2. Build and Start the Services

```bash
docker compose up --build -d
```

This will start:
- **Splunk** on `http://localhost:8000` (Web UI)
- **Spring Boot App** on `http://localhost:8080` (API)
- **Splunk HEC** on `http://localhost:8088` (HTTP Event Collector)

### 3. Verify Services are Running

```bash
docker compose ps
```

Expected output:
```
NAME             STATUS          PORTS
splunk           Up (healthy)    0.0.0.0:8000->8000/tcp, 0.0.0.0:8088->8088/tcp
spring-boot-app  Up              0.0.0.0:8080->8080/tcp
```

### 4. Login to Splunk

- **URL:** http://localhost:8000
- **Username:** `admin`
- **Password:** `ChangedPassword123!`

> **Important:** The password has the exclamation mark at the end: `ChangedPassword123!`

---

## API Endpoints

### Test Endpoint

```bash
curl http://localhost:8080/api/test
```

**Response:**
```json
{"status": "ok", "message": "Splunk Spring Boot app is running latest"}
```

**Logs generated:**
```
ACTION=API_TEST STATUS=INITIATED customerId=12345
ACTION=API_TEST STATUS=SUCCESS orderId=99887
```

### Orders Endpoint

```bash
curl -X GET http://localhost:8080/api/v1/orders
```

**Response:**
```
Order Created Successfully
```

**Logs generated:**
```
ACTION=CREATE_ORDER STATUS=INITIATED customerId=12345
ACTION=CREATE_ORDER STATUS=SUCCESS orderId=99887
```

---

## Splunk Queries

Once you've generated some logs by calling the API endpoints above, go to the **Search & Reporting** app in Splunk and try these queries.

> **Tip:** Set the time range picker to **"Last 15 minutes"** or **"All time"** to ensure you see recent logs.

### Basic Queries

| Query | Description |
|---|---|
| `sourcetype="splunk-logback" source="splunk-spring-boot"` | All logs from the Spring Boot app |
| `index=main` | All events in the main index |

### Filtered Queries

| Query | Description |
|---|---|
| `sourcetype="splunk-logback" ACTION=API_TEST` | Filter logs for API_TEST action |
| `sourcetype="splunk-logback" ACTION=CREATE_ORDER` | Filter logs for CREATE_ORDER action |
| `sourcetype="splunk-logback" STATUS=SUCCESS` | Filter logs for SUCCESS status |
| `sourcetype="splunk-logback" STATUS=FAILED` | Filter logs for FAILED status |
| `sourcetype="splunk-logback" customerId=12345` | Filter logs by specific customer ID |

### Statistical Queries

| Query | Description |
|---|---|
| `sourcetype="splunk-logback" \| stats count by ACTION` | Count of events by action type |
| `sourcetype="splunk-logback" \| stats count by STATUS` | Count of events by status |
| `sourcetype="splunk-logback" \| timechart count` | Timeline of events |
| `sourcetype="splunk-logback" \| stats count by source` | Count of events by source |

---

## Debugging & Troubleshooting

### Check Container Status

```bash
# Check all containers
docker compose ps

# Check Splunk container specifically
docker ps --filter "name=splunk"

# Check Spring Boot app container
docker ps --filter "name=spring-boot-app"
```

### View Container Logs

```bash
# Splunk logs
docker compose logs splunk

# Spring Boot app logs
docker compose logs spring-boot-app

# Follow logs in real-time
docker compose logs -f spring-boot-app
```

### Test Splunk HEC Endpoint from Host Machine

```bash
# Test HEC connectivity from host (use the docker host)
curl -k http://localhost:8088/services/health/healthcheck
```

### Test Splunk HEC from Inside Docker Network

```bash
# Exec into the Spring Boot container
docker exec -it spring-boot-app /bin/bash

# Inside the container, test HEC connectivity
curl -k http://splunk:8088/services/health/healthcheck
```

### Send a Test Event to HEC via Curl

```bash
# Send a test event to Splunk HEC from the host machine
curl -k -X POST \
  http://localhost:8088/services/collector/event \
  -H "Authorization: Splunk my-secret-splunk-token-123" \
  -H "Content-Type: application/json" \
  -d '{"event":"Test log from curl", "source":"test", "sourcetype":"splunk-logback"}'
```

### Validate HEC Token is Working

```bash
# Test HEC token from inside the Splunk container
docker exec splunk curl -k http://localhost:8088/services/health/healthcheck
```

### Search Splunk Logs via REST API

```bash
# Search for all events from the main index (from host)
curl -k -u admin:ChangedPassword123! \
  "http://localhost:8000/services/search/jobs/export" \
  -d "search=sourcetype%3D%22splunk-logback%22&output_mode=json&max_count=100"
```

### Reset Splunk Password (if needed)

```bash
# Stop and remove the Splunk container
docker compose down

# Remove the Splunk data volume (optional, will wipe all data)
docker volume rm splunk-spring-boot_splunk-data
```

```bash
# Rebuild and restart
docker compose up --build -d
```

---

## Environment Variables

| Variable | Value | Description |
|---|---|---|
| `SPLUNK_PASSWORD` | `ChangedPassword123!` | Splunk admin password |
| `SPLUNK_START_ARGS` | `--accept-license` | Accept Splunk license on start |
| `SPLUNK_HEC_ENABLE` | `true` | Enable HTTP Event Collector |
| `SPLUNK_HEC_TOKEN` | `my-secret-splunk-token-123` | HEC authentication token |
| `SPLUNK_HEC_SSL` | `false` | Disable SSL for HEC |

---

## Ports Reference

| Port | Service | Purpose |
|---|---|---|
| `8000` | Splunk Web UI | Splunk Search & Reporting interface |
| `8088` | Splunk HEC | HTTP Event Collector (log ingestion) |
| `8080` | Spring Boot App | REST API endpoints |

---

## Key Configuration Files

| File | Purpose |
|---|---|
| `docker-compose.yml` | Defines Splunk and Spring Boot services |
| `spring-boot-app/src/main/resources/logback-spring.xml` | Logback HEC appender configuration |
| `spring-boot-app/src/main/resources/application.yml` | Spring Boot application settings |
| `spring-boot-app/src/main/java/com/example/ApiController.java` | API test endpoint |
| `spring-boot-app/src/main/java/com/example/OrderController.java` | Orders endpoint |

---

## Project Structure

```
splunk-spring-boot/
├── docker-compose.yml              # Splunk + Spring Boot service definitions
├── spring-boot-app/
│   ├── pom.xml                     # Maven build config (Spring Boot, Logback, Splunk HEC)
│   └── src/main/
│       ├── java/com/example/
│       │   ├── Application.java    # Spring Boot entry point
│       │   ├── ApiController.java  # /api/test endpoint
│       │   └── OrderController.java# /api/v1/orders endpoint
│       └── resources/
│           ├── application.yml         # Spring Boot app settings
│           └── logback-spring.xml      # Logback HEC appender config
└── docs/
    └── images/
        └── hero-banner.svg
```

---

## Important Notes

1. **Docker Platform:** The Splunk container uses `platform: linux/amd64` for Apple Silicon Macs. If you're on an Intel/AMD machine, you can remove this line from `docker-compose.yml`.

2. **Splunk Startup:** Splunk takes 2-3 minutes to fully start. The health check will wait until it's ready before starting the Spring Boot app.

3. **Password Note:** The Splunk admin password is `ChangedPassword123!` (with exclamation mark at the END, not the beginning).

4. **HEC Token:** The HEC token configured in the logback appender is `my-secret-splunk-token-123`. This must match the token configured in Splunk.

5. **Log Index:** All logs are sent to the `main` index with `sourcetype=splunk-logback` and `source=splunk-spring-boot`.

---

## Stopping the Services

```bash
docker compose down
```

To remove all data and volumes:
```bash
docker compose down -v