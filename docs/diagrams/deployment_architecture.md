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