8. Authentication architecture
   We will use short-lived JWT access tokens and rotating refresh tokens.
   Authentication sequence


sequenceDiagram
actor User
participant App as Android
participant Auth as Spring Security
participant DB as PostgreSQL

    User->>App: Enter email and password
    App->>Auth: POST /api/v1/auth/login
    Auth->>DB: Find user and membership
    DB-->>Auth: User details
    Auth->>Auth: Verify password hash
    Auth->>Auth: Generate access token
    Auth->>Auth: Generate refresh token
    Auth->>DB: Store refresh token hash
    Auth-->>App: Access + refresh tokens
    App->>App: Securely store tokens
    App-->>User: Open dashboard


Token design
Token	Purpose	Storage
Access token	Authenticate API requests	In-memory where practical
Refresh token	Renew access session	Android Keystore-backed secure storage
Refresh token hash	Server-side session validation	PostgreSQL

Additional rules:
- Access tokens must expire.
- Refresh tokens must rotate on use.
- Reuse of revoked refresh tokens must be detected.
- Logout must revoke the session.
- Authorization must be checked on every protected request.
  We will use Android Keystore-backed encryption for sensitive local credentials rather than storing raw tokens in ordinary DataStore preferences.

