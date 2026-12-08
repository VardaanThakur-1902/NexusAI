6. Database indexing and optimization
   A production-oriented database needs more than correct tables.

We will plan indexes based on expected query patterns.
Table	Index	Purpose
users	UNIQUE(email)	Login lookup
memberships	(organization_id, user_id)	Membership lookup
documents	(organization_id, status)	Document listing
document_chunks	(document_version_id, chunk_index)	Ordered retrieval
document_embeddings	HNSW on embedding	Vector search
conversations	(organization_id, user_id, updated_at)	Conversation history
messages	(conversation_id, created_at)	Chat history
tasks	(organization_id, status, due_date)	Task dashboard
task_assignments	(membership_id, task_id)	Assigned tasks
approval_steps	(approver_membership_id, status)	Pending approvals
notifications	(recipient_membership_id, read_at)	Notification inbox
audit_logs	(organization_id, created_at)	Audit retrieval
outbox_events	Partial index on unpublished events	Event processing

For vector search, we will start with an HNSW index using cosine distance. We will benchmark it against actual query workloads before deciding on production tuning.