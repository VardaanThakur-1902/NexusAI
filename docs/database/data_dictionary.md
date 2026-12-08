1. organizations
   Column	Type	Constraint
   id	UUID	PK
   name	VARCHAR(150)	NOT NULL
   slug	VARCHAR(100)	UNIQUE
   domain	VARCHAR(255)	NULL
   status	VARCHAR(20)	NOT NULL
   created_at	TIMESTAMPTZ	NOT NULL
   updated_at	TIMESTAMPTZ	NOT NULL

2. users

Stores global user identity and login credentials.
Column	Type	Constraint
id	UUID	PK
full_name	VARCHAR(150)	NOT NULL
email	VARCHAR(255)	UNIQUE, NOT NULL
password_hash	VARCHAR(255)	NOT NULL
status	VARCHAR(20)	NOT NULL
email_verified_at	TIMESTAMPTZ	NULL
created_at	TIMESTAMPTZ	NOT NULL
updated_at	TIMESTAMPTZ	NOT NULL

3. organization_memberships

Connects a user to an organization.
Column	Type	Constraint
id	UUID	PK
organization_id	UUID	FK
user_id	UUID	FK
employee_code	VARCHAR(50)	NULL
status	VARCHAR(20)	NOT NULL
joined_at	TIMESTAMPTZ	NOT NULL

Unique constraint: (organization_id, user_id).

4. departments
   Column	Type	Constraint
   id	UUID	PK
   organization_id	UUID	FK
   name	VARCHAR(120)	NOT NULL
   description	TEXT	NULL
   manager_membership_id	UUID	NULL
   created_at	TIMESTAMPTZ	NOT NULL

Unique constraint: (organization_id, name).

5. employee_profiles
   Column	Type	Constraint
   membership_id	UUID	PK, FK
   department_id	UUID	NULL
   designation	VARCHAR(120)	NULL
   phone	VARCHAR(30)	NULL
   profile_image_key	TEXT	NULL
   employment_date	DATE	NULL

The membership ID acts as the profile's primary key.
Group B: Roles and permissions
6. roles
   Column	Type
   id	UUID PK
   organization_id	UUID NULL
   name	VARCHAR(80)
   description	TEXT
   is_system_role	BOOLEAN
   created_at	TIMESTAMPTZ

A NULL organization ID can represent a seeded global role. Organization-specific roles will carry an organization ID.

7. permissions
   Column	Type
   id	UUID PK
   permission_key	VARCHAR(120) UNIQUE
   description	TEXT

Example permissions:
employee:read
employee:create
employee:update
document:upload
document:read
document:delete
task:create
task:assign
task:update
approval:review
analytics:view
audit:read


8. membership_roles
   Column	Type
   membership_id	UUID FK
   role_id	UUID FK
   assigned_at	TIMESTAMPTZ
   assigned_by	UUID NULL

Primary key: (membership_id, role_id).

9. role_permissions
   Column	Type
   role_id	UUID FK
   permission_id	UUID FK

Primary key: (role_id, permission_id).
Group C: Knowledge management and AI
10. documents
    Column	Type
    id	UUID PK
    organization_id	UUID FK
    uploaded_by_membership_id	UUID
    title	VARCHAR(255)
    original_filename	VARCHAR(255)
    storage_key	TEXT
    mime_type	VARCHAR(100)
    file_size_bytes	BIGINT
    status	VARCHAR(30)
    visibility	VARCHAR(20)
    current_version_id	UUID NULL
    created_at	TIMESTAMPTZ
    updated_at	TIMESTAMPTZ

11. document_versions
    Column	Type
    id	UUID PK
    organization_id	UUID
    document_id	UUID
    version_number	INTEGER
    checksum_sha256	VARCHAR(64)
    storage_key	TEXT
    processing_status	VARCHAR(30)
    created_at	TIMESTAMPTZ

Unique: (document_id, version_number).

12. document_chunks
    Column	Type
    id	UUID PK
    organization_id	UUID
    document_version_id	UUID
    chunk_index	INTEGER
    content	TEXT
    page_number	INTEGER NULL
    token_count	INTEGER
    metadata	JSONB
    created_at	TIMESTAMPTZ

Unique: (document_version_id, chunk_index).

13. document_embeddings
    Column	Type
    id	UUID PK
    organization_id	UUID
    chunk_id	UUID UNIQUE
    embedding	VECTOR(1536)
    model_name	VARCHAR(120)
    created_at	TIMESTAMPTZ

We will initially standardize on an embedding model with 1536 dimensions. If we change to a model with a different dimension, we will migrate the vector storage and re-embed the existing content.

14. document_user_grants
    Column	Type
    organization_id	UUID
    document_id	UUID
    membership_id	UUID
    permission	VARCHAR(20)
    created_at	TIMESTAMPTZ

Primary key: (document_id, membership_id).

For role-based and department-based grants, we will introduce corresponding document_role_grants and document_department_grants tables.
Group D: AI conversations
15. conversations
    Column	Type
    id	UUID PK
    organization_id	UUID
    user_id	UUID
    title	VARCHAR(255)
    status	VARCHAR(20)
    created_at	TIMESTAMPTZ
    updated_at	TIMESTAMPTZ

16. messages
    Column	Type
    id	UUID PK
    organization_id	UUID
    conversation_id	UUID
    role	VARCHAR(20)
    content	TEXT
    model_name	VARCHAR(120) NULL
    input_tokens	INTEGER NULL
    output_tokens	INTEGER NULL
    latency_ms	BIGINT NULL
    created_at	TIMESTAMPTZ

17. message_sources
    Column	Type
    id	UUID PK
    organization_id	UUID
    message_id	UUID
    chunk_id	UUID
    document_id	UUID
    page_number	INTEGER NULL
    relevance_score	DOUBLE PRECISION NULL

18. ai_feedback
    Column	Type
    id	UUID PK
    organization_id	UUID
    message_id	UUID
    user_id	UUID
    rating	SMALLINT
    feedback_text	TEXT NULL
    created_at	TIMESTAMPTZ

19. ai_usage_logs
    Column	Type
    id	UUID PK
    organization_id	UUID
    user_id	UUID
    model_name	VARCHAR(120)
    input_tokens	INTEGER
    output_tokens	INTEGER
    request_status	VARCHAR(30)
    created_at	TIMESTAMPTZ

Group E: Task and approval workflows
20. tasks
    Column	Type
    id	UUID PK
    organization_id	UUID
    title	VARCHAR(255)
    description	TEXT
    priority	VARCHAR(20)
    status	VARCHAR(30)
    created_by_membership_id	UUID
    due_date	TIMESTAMPTZ NULL
    created_at	TIMESTAMPTZ
    updated_at	TIMESTAMPTZ

21. task_assignments
    Column	Type
    id	UUID PK
    organization_id	UUID
    task_id	UUID
    membership_id	UUID
    assigned_at	TIMESTAMPTZ

Unique: (task_id, membership_id).

22. task_comments
    Column	Type
    id	UUID PK
    organization_id	UUID
    task_id	UUID
    author_membership_id	UUID
    comment	TEXT
    created_at	TIMESTAMPTZ

23. task_history
    Column	Type
    id	UUID PK
    organization_id	UUID
    task_id	UUID
    changed_by_membership_id	UUID
    old_status	VARCHAR(30)
    new_status	VARCHAR(30)
    created_at	TIMESTAMPTZ

24. approval_requests
    Column	Type
    id	UUID PK
    organization_id	UUID
    requester_membership_id	UUID
    request_type	VARCHAR(50)
    title	VARCHAR(255)
    description	TEXT
    status	VARCHAR(30)
    created_at	TIMESTAMPTZ

25. approval_steps
    Column	Type
    id	UUID PK
    organization_id	UUID
    request_id	UUID
    approver_membership_id	UUID
    sequence_number	INTEGER
    status	VARCHAR(30)
    decision_at	TIMESTAMPTZ NULL
    comments	TEXT NULL

26. approval_history
    Column	Type
    id	UUID PK
    organization_id	UUID
    request_id	UUID
    approval_step_id	UUID NULL
    actor_membership_id	UUID
    action	VARCHAR(30)
    comments	TEXT NULL
    created_at	TIMESTAMPTZ

Group F: Security and infrastructure
27. refresh_tokens
    Column	Type
    id	UUID PK
    user_id	UUID
    token_hash	VARCHAR(255)
    expires_at	TIMESTAMPTZ
    revoked_at	TIMESTAMPTZ NULL
    created_at	TIMESTAMPTZ

28. notifications
    Column	Type
    id	UUID PK
    organization_id	UUID
    recipient_membership_id	UUID
    title	VARCHAR(255)
    body	TEXT
    type	VARCHAR(50)
    read_at	TIMESTAMPTZ NULL
    created_at	TIMESTAMPTZ

29. device_tokens
    Column	Type
    id	UUID PK
    user_id	UUID
    fcm_token	TEXT UNIQUE
    device_type	VARCHAR(30)
    last_seen_at	TIMESTAMPTZ

30. audit_logs
    Column	Type
    id	UUID PK
    organization_id	UUID
    actor_user_id	UUID NULL
    action	VARCHAR(120)
    entity_type	VARCHAR(100)
    entity_id	UUID NULL
    ip_address	INET NULL
    metadata	JSONB
    created_at	TIMESTAMPTZ

31. outbox_events
    Column	Type
    id	UUID PK
    organization_id	UUID NULL
    aggregate_type	VARCHAR(100)
    aggregate_id	UUID
    event_type	VARCHAR(150)
    payload	JSONB
    created_at	TIMESTAMPTZ
    published_at	TIMESTAMPTZ NULL
    attempts	INTEGER