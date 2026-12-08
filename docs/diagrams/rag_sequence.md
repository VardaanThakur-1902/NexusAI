7. AI RAG architecture
   This is the most technically important part of NexusAI.

We will separate document ingestion from question answering.


sequenceDiagram
actor Admin
participant Android
participant API as Spring Boot
participant Storage as Object Storage
participant Worker as Ingestion Worker
participant Extract as Apache Tika/OCR
participant Embed as Embedding API
participant DB as PostgreSQL

    Admin->>Android: Select PDF
    Android->>API: Upload document
    API->>API: Validate permission and file
    API->>Storage: Store original file
    API->>DB: Save document metadata
    API->>DB: Create processing event
    API-->>Android: Upload accepted

    Worker->>DB: Claim processing event
    Worker->>Storage: Download document
    Worker->>Extract: Extract text
    Extract-->>Worker: Extracted content
    Worker->>Worker: Clean and chunk text
    Worker->>Embed: Generate embeddings
    Embed-->>Worker: Vector embeddings
    Worker->>DB: Save chunks and vectors
    Worker->>DB: Mark document ready

Document ingestion rules
- Validate MIME type and actual file content.
- Limit file size.
- Calculate SHA-256 checksums.
- Store original documents in object storage.
- Preserve document version information.
- Preserve page numbers and section metadata.
- Make processing idempotent.
- Record failed ingestion attempts.
- Do not expose partially processed documents as searchable.
  
7.2 AI question-answering sequence

sequenceDiagram
actor Employee
participant Android
participant API as Spring Boot
participant Auth as Authorization
participant RAG as RAG Service
participant DB as PostgreSQL
participant LLM as AI Provider

    Employee->>Android: Ask question
    Android->>API: POST /api/v1/ai/chat
    API->>Auth: Validate user and tenant
    Auth-->>API: Authorized identity

    API->>RAG: Process question
    RAG->>LLM: Generate query embedding
    LLM-->>RAG: Query vector

    RAG->>DB: Search authorized vectors
    DB-->>RAG: Relevant chunks
    RAG->>RAG: Build grounded context

    RAG->>LLM: Generate answer
    LLM-->>RAG: Answer
    RAG->>RAG: Validate citations
    RAG-->>API: Answer and sources

    API->>DB: Save messages and source records
    API-->>Android: Structured response
    Android-->>Employee: Display answer and citations

Retrieval security
The vector query must filter results using:
1. Organization ID.
2. Document processing status.
3. Document version status.
4. User or role permissions.
5. Department permissions, where applicable.
6. Document visibility rules.
   We will implement the retrieval authorization logic in the backend, not in Android.

Also, retrieved document text will be treated as untrusted input. Document content cannot be allowed to override system instructions or authorize actions.