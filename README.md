# Secure Trade Gateway

A zero-trust API gateway in front of a real-time order-matching system, built as Java 21 / Spring Boot microservices.

Every request is authenticated (OAuth2/JWT), rate-limited and inspected at the gateway before it reaches trading. Orders flow through Kafka to a price-time priority matching engine, and every request is written to an audit trail.

> Status: work in progress (Day 1 of 14 — project scaffold).

## Architecture (planned)

```
Client ──> API Gateway ──> Order Service ──> Kafka ──> Matching Engine
             │   │               │             │
         Keycloak Redis      PostgreSQL    Audit Service
        (verify JWT) (rate limits)          (audit.events)
```

| Service | Port | Responsibility |
| --- | --- | --- |
| `gateway` | 8080 | Single entry point: JWT auth, role checks, rate limiting, request inspection, routing |
| `order-service` | 8081 | Accepts and stores orders, publishes `orders.new`, records executed trades |
| `matching-engine` | 8082 | In-memory order book with price-time priority; publishes `trades.executed` |
| `audit-service` | 8083 | Consumes `audit.events` and stores the audit trail |

## Tech stack

Java 21 · Spring Boot 3.4 · Spring Cloud Gateway · Spring Security (OAuth2/JWT, Keycloak) · Apache Kafka · PostgreSQL · Redis · Docker Compose · Kubernetes (Helm) · GitHub Actions · Prometheus & Grafana · JUnit 5, Testcontainers · k6

## How to run

Prerequisites: JDK 21, Maven 3.9+, Docker.

```bash
# 1. Start infrastructure (PostgreSQL, Kafka, Redis)
docker compose up -d

# 2. Build all modules
mvn clean verify

# 3. Run a service (each in its own terminal)
mvn -pl gateway spring-boot:run
mvn -pl order-service spring-boot:run
mvn -pl matching-engine spring-boot:run
mvn -pl audit-service spring-boot:run

# 4. Check health
curl http://localhost:8081/actuator/health
```

## Roadmap

- [x] Day 1 — Multi-module scaffold and local infrastructure
- [ ] Orders API with PostgreSQL
- [ ] Price-time priority matching engine
- [ ] Kafka flow: orders → trades
- [ ] Spring Cloud Gateway routing
- [ ] OAuth2/JWT security with Keycloak
- [ ] Rate limiting and request inspection
- [ ] Audit service
- [ ] Metrics and Grafana dashboard
- [ ] CI/CD with GitHub Actions
- [ ] Kubernetes deployment with Helm
- [ ] Load test results

## License

MIT
