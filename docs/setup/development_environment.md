# NexusAI – Development Environment

## Phase 3: Development Environment Setup

### Technology Stack

| Component | Technology |
|---|---|
| Android | Kotlin, Jetpack Compose, Material 3 |
| Architecture | MVVM and Clean Architecture |
| Networking | Retrofit, OkHttp, Gson |
| Asynchronous operations | Kotlin Coroutines and StateFlow |
| Backend | Java 21, Spring Boot |
| Database | PostgreSQL 17 |
| Vector database extension | pgvector |
| Database migration | Flyway |
| Infrastructure | Docker Compose |
| Version control | Git |

## Local Services

| Service | Address |
|---|---|
| Spring Boot | localhost:8080 |
| PostgreSQL | localhost:5433 |
| REST health endpoint | /api/v1/health |
| Actuator health endpoint | /actuator/health |

## Android Connectivity

The Android emulator connects using 10.0.2.2:8080. Physical Android devices can connect using ADB reverse and 127.0.0.1:8080.

## Security

- Environment variables are excluded from Git.
- Database credentials are not embedded in Android source code.
- Cleartext HTTP is permitted only in debug builds.
- Production communication will use HTTPS.
- Spring Security protects non-public backend endpoints.

## Validation

- Android compilation and APK generation.
- Spring Boot integration testing.
- PostgreSQL connectivity.
- Flyway migration verification.
- pgvector similarity testing.
- Android unit testing.
- Retrofit response deserialization testing.
- Android-to-backend communication.
- Connection failure and recovery testing.

## Phase Deliverables

A reproducible local development environment, working backend and database, and an installable Android development application capable of communicating with the backend.