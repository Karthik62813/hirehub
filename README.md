# HireHub — Recruitment / Applicant Tracking System (ATS)

A realtime, scalable **Spring Boot microservices-ready** recruitment platform: recruiters post jobs, candidates apply, and recruiters move applicants through a hiring pipeline (`APPLIED → SHORTLISTED → INTERVIEW → OFFER → REJECTED`) with **live WebSocket notifications**.

> Built as a portfolio project modelled on the domain of **Sails Software** (their flagship products *JobAlign* — a high-volume ATS — and *My Talent Cloud* — an HRIS). Their stack is Java/Spring Boot microservices + React + Kafka/Redis/Elasticsearch on AWS/GCP, which this project mirrors.

---

## 1. What it does (60-second pitch)

Three roles — **CANDIDATE**, **RECRUITER**, **ADMIN**:

- **Recruiter** registers, posts jobs, sees applicants for their jobs, and advances them through the pipeline.
- **Candidate** registers, searches jobs, applies, and tracks their applications' status.
- When a candidate applies, the **recruiter gets a live notification**; when a recruiter changes a status, the **candidate gets a live notification** — both over authenticated WebSocket.

Everything is a secured REST API (JWT), documented with Swagger, tested end-to-end, and containerised with Docker.

---

## 2. Architecture (today: a clean modular monolith)

```
                         ┌──────────────────────────────┐
   React SPA  ──HTTP──▶  │        Spring Boot app         │
   (browser)  ◀─WS────   │                                │
                         │  Controller → Service → Repo   │  ← layered architecture
                         │  ┌─────────┬──────┬──────────┐ │
                         │  │  auth   │ job  │application│ │  ← feature packages
                         │  │(security│      │  (ATS)   │ │     (each is a future service)
                         │  │  + JWT) │      │          │ │
                         │  ├─────────┴──────┴──────────┤ │
                         │  │  notification (WebSocket)  │ │
                         │  └────────────────────────────┘ │
                         └───────────────┬────────────────┘
                                         │ JPA / Hibernate
                                   ┌─────▼─────┐
                                   │  H2 (dev) │  or  MySQL (prod)
                                   └───────────┘
```

The code is deliberately split **by feature** (`auth`, `job`, `application`, `notification`) rather than by layer, so each package is a **bounded context that can be lifted into its own microservice** (see §8).

---

## 3. Tech stack

| Area | Choice |
|------|--------|
| Language / runtime | Java 21 (compiled by JDK 23) |
| Framework | Spring Boot 3.4 (Spring Web, Data JPA, Security, Validation, WebSocket, Actuator) |
| Security | Spring Security 6 + **JWT** (jjwt) + BCrypt |
| Persistence | Spring Data JPA / Hibernate; **H2** (dev), **MySQL** (prod) |
| Realtime | STOMP over WebSocket |
| Docs | springdoc-openapi (Swagger UI) |
| Build | Maven (via wrapper `mvnw`) |
| Tests | JUnit 5, Mockito, Spring Boot Test |
| Container | Docker + docker-compose |
| Frontend | React (Vite) |

---

## 4. How to run

### Option A — instant local (H2 in-memory, zero setup)
```bash
cd backend
./mvnw spring-boot:run        # Windows: .\mvnw.cmd spring-boot:run
```
- API base: `http://localhost:8080`
- **Swagger UI (try the API here): http://localhost:8080/swagger-ui.html**
- H2 console: `http://localhost:8080/h2-console` (JDBC URL `jdbc:h2:mem:hirehub`, user `sa`, empty password)
- Health: `http://localhost:8080/actuator/health`

### Option B — with MySQL (prod profile)
```bash
cd backend
./mvnw spring-boot:run -Dspring-boot.run.profiles=prod   # needs MySQL on :3306
```

### Option C — Docker (app + MySQL together)
```bash
docker compose up --build     # from the project root
```

### End-to-end smoke test (app must be running)
```bash
bash smoke-test.sh            # 13 checks across the whole hiring flow + security
```

---

## 5. API reference

| Method | Path | Auth | Description |
|--------|------|------|-------------|
| POST | `/api/auth/register` | public | Register (CANDIDATE/RECRUITER) → returns JWT |
| POST | `/api/auth/login` | public | Login → returns JWT |
| GET | `/api/jobs?q=&page=&size=` | public | Search/list OPEN jobs (paginated) |
| GET | `/api/jobs/{id}` | public | Job detail |
| POST | `/api/jobs` | RECRUITER | Post a job |
| PUT | `/api/jobs/{id}` | RECRUITER (owner) | Update a job |
| PATCH | `/api/jobs/{id}/close` | RECRUITER (owner) | Close a job |
| GET | `/api/jobs/mine` | RECRUITER | My postings |
| POST | `/api/applications` | CANDIDATE | Apply to a job |
| GET | `/api/applications/mine` | CANDIDATE | My applications + statuses |
| GET | `/api/applications/job/{jobId}` | RECRUITER (owner) | Applicants for my job |
| PATCH | `/api/applications/{id}/status` | RECRUITER (owner) | Advance the pipeline |

**Auth usage:** send `Authorization: Bearer <token>` on protected calls. In Swagger UI, click **Authorize** and paste the token.

---

## 6. Realtime notifications (WebSocket)

- Client connects (STOMP over WebSocket) to `/ws`, sending the JWT in the CONNECT frame.
- `JwtChannelInterceptor` validates the token and attaches the user as the session Principal.
- Client subscribes to `/user/queue/notifications` (a **private** per-user destination).
- On apply / status-change, `NotificationService.convertAndSendToUser(email, ...)` pushes a `NotificationMessage` to just that user.

This is the "last hop to the browser." In the microservices design (§8) a **Notification service consumes a Kafka event** and then does this WebSocket push.

---

## 7. Project structure

```
backend/src/main/java/com/hirehub/
├── HirehubApplication.java        # @SpringBootApplication entry point
├── config/                        # SecurityConfig, WebSocketConfig, OpenApiConfig
├── security/                      # JwtService, JwtAuthenticationFilter, UserDetails, WS interceptor
├── common/exception/              # GlobalExceptionHandler (@RestControllerAdvice) + ApiError
├── auth/                          # User, Role, AuthController/Service, DTOs
├── job/                           # Job, JobController/Service/Repository, DTOs
├── application/                   # Application (ATS core), pipeline, DTOs
└── notification/                  # NotificationService + message (WebSocket push)
```

---

## 8. How it scales to microservices (the interview whiteboard)

```
                    ┌────────────────────┐
   React  ────────▶ │  API Gateway        │  (Spring Cloud Gateway: routing, JWT check, rate limit)
                    └─────────┬──────────┘
                              │  service discovery + central config
             ┌────────────────┼───────────────────────────┐
             │                │                            │
     ┌───────▼──────┐  ┌──────▼───────┐  ┌────────────────▼───────┐
     │ Auth service │  │ Job service  │  │ Application service     │
     │  (users,JWT) │  │  (postings)  │  │  (the ATS pipeline)     │
     └──────────────┘  └──────┬───────┘  └───────┬────────────────┘
                              │ emits             │ emits events
                              │ "JobPosted"       │ "ApplicationStatusChanged"
                              ▼                   ▼
                        ┌──────────── Kafka (event bus) ────────────┐
                        │                                            │
                ┌───────▼────────┐                        ┌──────────▼─────────┐
                │ Search service │                        │ Notification service│
                │ (Elasticsearch)│                        │ (consumes events →  │
                │ full-text jobs │                        │  WebSocket push)    │
                └────────────────┘                        └─────────────────────┘

  Cross-cutting: Eureka (discovery) · Spring Cloud Config · Resilience4j (circuit breakers) ·
                 Redis (cache) · database-per-service · deploy as containers on AWS ECS/EKS.
```

**Why each piece exists:**
- **API Gateway** — one entry point; validates the JWT once, routes to services, rate-limits.
- **Eureka / Config Server** — services find each other; config lives centrally, not in each jar.
- **Kafka** — decouples services: Application service just publishes an event; Search & Notification react independently (this is how it stays fast under high volume — the JobAlign use-case).
- **Elasticsearch** — `LIKE '%java%'` in SQL can't use an index (full scan). Full-text search over millions of jobs needs an inverted index → Elasticsearch.
- **Redis** — cache hot reads (job listings) so we don't hit the DB every time.
- **Resilience4j** — if one service is slow/down, circuit breakers stop cascading failures.
- **AWS** — S3 (resume files), RDS (MySQL), SES (emails), ECS/EKS (run containers), CloudWatch (logs/metrics).

---

## 9. Concept → code map (what to study, and where it lives)

| Spring / Java concept | Where in this repo |
|-----------------------|--------------------|
| Dependency Injection (constructor) | every `@Service`/`@RestController` (`@RequiredArgsConstructor`) |
| Auto-configuration / starters / profiles | `pom.xml`, `application.yml` (dev vs prod) |
| REST controllers, DTO vs Entity | `*Controller.java`, `dto/*Request/*Response` records |
| Spring Data JPA, relationships, pagination | `*Repository.java`, `Job`/`Application` entities |
| **N+1 problem** & fix | `JobRepository.search` (`JOIN FETCH`), `@EntityGraph` |
| `@Transactional`, dirty checking | `JobService.update`, `ApplicationService.updateStatus` |
| Bean Validation | `dto/*Request` (`@NotBlank`, `@Email`, `@Size`) |
| Global error handling | `common/exception/GlobalExceptionHandler` |
| Spring Security filter chain | `config/SecurityConfig` |
| JWT (stateless auth) | `security/JwtService`, `JwtAuthenticationFilter` |
| Method security (`@PreAuthorize`) | `JobController`, `ApplicationController` |
| WebSocket realtime | `config/WebSocketConfig`, `notification/*`, `security/JwtChannelInterceptor` |
| Testing (JUnit + Mockito) | `src/test/.../JwtServiceTest`, `AuthServiceTest` |
| Actuator, OpenAPI | `application.yml`, `config/OpenApiConfig` |

---

## 10. Likely interview questions this project lets you answer

- *Walk me through your project.* → §1 + §2.
- *How would you turn this into microservices / make it scale?* → §8.
- *What is JWT and why stateless?* → `JwtService` + §6.
- *Explain the N+1 problem and how you avoided it.* → `JobRepository`.
- *DTO vs Entity — why not return the entity?* → DTO records; never expose `password`.
- *How do you handle errors centrally?* → `GlobalExceptionHandler`.
- *How does `@Transactional` work / dirty checking?* → `ApplicationService.updateStatus`.
- *How did you do realtime?* → WebSocket/STOMP, per-user destinations (§6).
- *Where would Kafka / Redis / Elasticsearch fit?* → §8.

> Honesty note: present this as a **personal project built to production standards**, not paid work experience.
