1. Architecture decisions
   Before drawing diagrams, let's finalize the architecture.
   Area	Final decision
   Android	Native Kotlin
   UI	Jetpack Compose + Material 3
   Android architecture	MVVM + Clean Architecture
   Backend	Spring Boot 3.x
   Backend language	Java 21
   Backend architecture	Modular Monolith
   API	REST + JSON
   Authentication	Spring Security + JWT
   Database	PostgreSQL
   Vector search	pgvector
   ORM	Spring Data JPA + Hibernate
   Migrations	Flyway
   Cache	Redis (optional initially)
   AI integration	Spring AI
   Document storage	S3-compatible object storage
   Async processing	Transactional Outbox + background workers
   Notifications	Firebase Cloud Messaging
   Deployment	Docker

Why modular monolith instead of microservices?
We will implement one Spring Boot deployment containing independently organized business modules.

For example:
- Authentication module
- Organization module
- Employee module
- Knowledge module
- AI module
- Task module
- Approval module
- Analytics module
- Notification module
- Audit module
  Each module will have defined interfaces and its own business responsibilities.

This provides enterprise-style separation without introducing the operational complexity of multiple independently deployed services.

We will use the transactional outbox pattern for reliable event publishing. Kafka can be introduced later if the application requires independent event consumers or higher event throughput.

This also keeps the development environment manageable on your 8 GB RAM laptop.

2. Complete system architecture
   2.1 High-level architecture diagram
   This is the main architecture that will guide the entire project.


flowchart TB
subgraph CLIENT["ANDROID CLIENT"]
UI["Jetpack Compose UI"]
VM["ViewModels - MVVM"]
DOMAIN["Domain Layer - Use Cases"]
DATA["Data Layer - Repositories"]
LOCAL["Room + DataStore"]
NET["Retrofit + OkHttp"]
UI --> VM
VM --> DOMAIN
DOMAIN --> DATA
DATA --> LOCAL
DATA --> NET
end

    subgraph BACKEND["SPRING BOOT MODULAR MONOLITH"]
        API["REST Controllers"]
        SEC["Spring Security + JWT"]
        AUTH["Authentication"]
        ORG["Organization + Employee"]
        KNOW["Knowledge Management"]
        AI["AI Assistant + RAG"]
        TASK["Task Management"]
        APPROVAL["Approval Engine"]
        ANALYTICS["Analytics"]
        NOTIFY["Notifications"]
        AUDIT["Audit"]
        API --> SEC
        SEC --> AUTH
        SEC --> ORG
        SEC --> KNOW
        SEC --> AI
        SEC --> TASK
        SEC --> APPROVAL
        SEC --> ANALYTICS
        SEC --> NOTIFY
        SEC --> AUDIT
    end

    subgraph DATA_LAYER["DATA AND STORAGE"]
        PG[("PostgreSQL + pgvector")]
        REDIS[("Redis Cache")]
        STORAGE[("S3 / MinIO")]
        OUTBOX[("Outbox Events")]
    end

    subgraph AI_LAYER["AI SERVICES"]
        EXTRACT["Apache Tika + OCR"]
        EMBED["Embedding API"]
        RETRIEVE["Hybrid Retrieval"]
        RERANK["Reranking"]
        LLM["LLM API"]
    end

    subgraph INFRA["SUPPORTING SERVICES"]
        FCM["Firebase Cloud Messaging"]
        OBS["Logs + Metrics + Monitoring"]
    end

    NET --> API
    AUTH --> PG
    ORG --> PG
    KNOW --> PG
    KNOW --> STORAGE
    KNOW --> EXTRACT
    EXTRACT --> EMBED
    EMBED --> PG
    AI --> RETRIEVE
    RETRIEVE --> PG
    RETRIEVE --> RERANK
    RERANK --> LLM
    AI --> PG
    TASK --> PG
    APPROVAL --> PG
    ANALYTICS --> PG
    NOTIFY --> FCM
    AUDIT --> PG
    BACKEND --> REDIS
    BACKEND --> OUTBOX
    BACKEND --> OBS

2.2 Architecture layer responsibilities
Layer	Responsibility
Android UI	Displays screens and collects user input
ViewModel	Manages UI state and user interactions
Domain	Contains business rules and use cases
Data	Handles local and remote data access
REST API	Receives requests from Android
Security	Validates identity and permissions
Business modules	Execute enterprise operations
PostgreSQL	Stores business and application data
pgvector	Performs vector similarity search
Object storage	Stores uploaded documents
AI layer	Processes queries and generates answers
Background workers	Process documents and events
Observability	Monitors application behavior

2.3 Request lifecycle
Consider an employee opening their task list.


sequenceDiagram
actor Employee
participant Android
participant API as Spring Boot API
participant Security as Spring Security
participant Task as Task Service
participant DB as PostgreSQL

    Employee->>Android: Open My Tasks
    Android->>API: GET /api/v1/tasks
    API->>Security: Validate JWT
    Security-->>API: Authenticated user and tenant
    API->>Task: Get authorized tasks
    Task->>DB: Query tasks and assignments
    DB-->>Task: Task records
    Task-->>API: Task response
    API-->>Android: JSON response
    Android-->>Employee: Display task list

Important: the organization and membership context will be established from the authenticated server-side identity.
We will never trust a client-supplied tenant ID as proof of access.

10. Deployment architecture
    Our deployment will initially use Docker containers.


flowchart TB
USER["Android User"]
INTERNET["Internet / HTTPS"]
BACKEND["Spring Boot Container"]
DB[("PostgreSQL Container")]
STORAGE[("S3 / MinIO")]
REDIS[("Redis - Optional")]
WORKER["Background Processing"]
AI["External AI Provider"]
FCM["Firebase Cloud Messaging"]
MONITOR["Monitoring"]

    USER --> INTERNET
    INTERNET --> BACKEND
    BACKEND --> DB
    BACKEND --> STORAGE
    BACKEND --> REDIS
    BACKEND --> WORKER
    WORKER --> DB
    WORKER --> STORAGE
    WORKER --> AI
    BACKEND --> AI
    BACKEND --> FCM
    BACKEND --> MONITOR
    WORKER --> MONITOR

Deployment components
Component	Initial environment
Android	Physical device / emulator
Spring Boot	Docker
PostgreSQL	Docker
pgvector	PostgreSQL extension
MinIO	Local object storage
Redis	Optional Docker service
AI API	Cloud provider
FCM	Firebase project
Monitoring	Structured logs initially

We will keep the infrastructure lean during development. Kafka, Kubernetes and other heavier infrastructure are not prerequisites for the first release.