# EV Charging Station Manager

A Spring Boot service that simulates the backend of a distributed EV charging network. It manages charger registration and status, drives charging sessions through their lifecycle, streams real-time charging events over WebSocket/STOMP, and produces usage-based billing records.

The project is self-contained: it boots on an embedded H2 database with seed data, exposes a Swagger UI, and needs no external services to run.

## Tech Stack

- Java 17
- Spring Boot 3.3.5 (Web MVC, WebSocket, Data JPA, Validation)
- STOMP over WebSocket with SockJS fallback
- H2 in-memory database (create-drop)
- springdoc-openapi 2.6 (Swagger UI)
- Maven
- JUnit 5, Mockito, AssertJ

## Run Locally

From the project root:

```bash
mvn spring-boot:run
```

Run the tests:

```bash
mvn test
```

The API listens on `http://localhost:8080`.

| Resource    | URL                                      |
| ----------- | ---------------------------------------- |
| Swagger UI  | `http://localhost:8080/swagger-ui.html`  |
| OpenAPI doc | `http://localhost:8080/v3/api-docs`      |
| H2 console  | `http://localhost:8080/h2-console`       |
| WebSocket   | `ws://localhost:8080/ws` (SockJS)        |

H2 console credentials:

- JDBC URL: `jdbc:h2:mem:ev_charging`
- Username: `sa`
- Password: *(blank)*

The schema is recreated on every startup (`ddl-auto: create-drop`) and `data.sql` seeds three chargers (IDs `1001`, `1002`, `1003`) so the API has something to query immediately.

## Architecture

The code is organized by domain under `com.evcharging.network`:

```
charger/    Charger entity, status enum, repository, service, REST controller
session/    ChargingSession entity, status enum, repository, service, REST controller
billing/    BillingRecord entity, repository, service, REST controller
realtime/   ChargingEvent record + types, STOMP publisher, simulate endpoint
config/     WebSocket/STOMP config, OpenAPI metadata
common/     NotFoundException, ApiError, GlobalExceptionHandler
dto/        Request and response records used by the controllers
```

### Domain model

- **Charger** — station, location, connector type, max kW, and a `ChargerStatus` of `AVAILABLE`, `CHARGING`, `OFFLINE`, or `FAULTED`.
- **ChargingSession** — links a charger to a vehicle ID, tracks accumulated energy, and has a `SessionStatus` of `ACTIVE` or `COMPLETED`.
- **BillingRecord** — one-to-one with a completed session; captures energy delivered, the rate applied, and the total cost.

### Session lifecycle

1. `POST /api/sessions/start` requires the charger to be `AVAILABLE` with no other active session. The session is created, the charger flips to `CHARGING`, and a `CHARGING_STARTED` event is published.
2. `POST /api/sessions/{id}/energy` adds the request's `energyKwh` to the running total (it is **additive**, not absolute) and emits an `ENERGY_USAGE_UPDATED` event.
3. `POST /api/sessions/{id}/stop` adds the final `energyKwh` delta, marks the session `COMPLETED`, returns the charger to `AVAILABLE`, emits `CHARGING_STOPPED`, and creates a billing record.

### Billing

`BillingService` charges a flat **$0.42 per kWh**, rounded `HALF_UP` to two decimals. Records are idempotent per session: stopping the same session twice will not create a duplicate billing record.

## REST API

All endpoints accept and return JSON. Validation errors return HTTP `400`, missing entities return `404`, and lifecycle conflicts (e.g. starting a session on an unavailable charger) return `409`. The error body is a uniform `ApiError` record with `timestamp`, `status`, `error`, and `details`.

### Chargers

```text
GET    /api/chargers
POST   /api/chargers
GET    /api/chargers/{id}
PATCH  /api/chargers/{id}/status
```

### Sessions

```text
GET    /api/sessions
GET    /api/sessions/{id}
POST   /api/sessions/start
POST   /api/sessions/{id}/energy
POST   /api/sessions/{id}/stop
```

### Billing

```text
GET    /api/billing
GET    /api/billing/session/{sessionId}
```

### Events

```text
POST   /api/events/simulate
```

### Quick walkthrough

List the seeded chargers:

```bash
curl http://localhost:8080/api/chargers
```

Start a session on charger `1001`:

```bash
curl -X POST http://localhost:8080/api/sessions/start \
  -H "Content-Type: application/json" \
  -d '{"chargerId":1001,"vehicleId":"VIN-DEMO-001"}'
```

Stream energy usage (each call is additive):

```bash
curl -X POST http://localhost:8080/api/sessions/1/energy \
  -H "Content-Type: application/json" \
  -d '{"energyKwh":12.75}'
```

Stop the session and generate a bill:

```bash
curl -X POST http://localhost:8080/api/sessions/1/stop \
  -H "Content-Type: application/json" \
  -d '{"energyKwh":8.25}'
```

Inspect billing records:

```bash
curl http://localhost:8080/api/billing
```

## Real-Time Events (WebSocket / STOMP)

A SockJS-enabled STOMP endpoint is available at:

```text
ws://localhost:8080/ws
```

Two topics are published to:

| Topic                          | Purpose                                       |
| ------------------------------ | --------------------------------------------- |
| `/topic/charging-events`       | Firehose of every event in the network        |
| `/topic/chargers/{chargerId}`  | Events scoped to a single charger             |

Every REST mutation emits an event automatically. The event payload is:

```json
{
  "type": "CHARGING_STARTED",
  "chargerId": 1001,
  "sessionId": 1,
  "chargerStatus": "CHARGING",
  "energyKwh": null,
  "message": "Charging started on charger 1001 for session 1",
  "occurredAt": "2026-04-29T12:00:00Z"
}
```

`type` is one of:

- `CHARGER_CONNECTED`
- `CHARGER_AVAILABLE`
- `CHARGING_STARTED`
- `ENERGY_USAGE_UPDATED`
- `CHARGING_STOPPED`
- `CHARGER_OFFLINE`
- `CHARGER_FAULTED`

To inject an event without going through the session/charger flow (handy for testing dashboards):

```bash
curl -X POST http://localhost:8080/api/events/simulate \
  -H "Content-Type: application/json" \
  -d '{"chargerId":1001,"sessionId":1,"type":"ENERGY_USAGE_UPDATED","energyKwh":21.0}'
```

## Tests

Unit tests live under `src/test/java`:

- `BillingServiceTest` — verifies the per-kWh rate, rounding, and that a billing record is built from a completed session.
- `ChargingSessionServiceTest` — covers the start/stop lifecycle, the "charger must be AVAILABLE" guard, and that stopping a session both completes it and triggers billing.
