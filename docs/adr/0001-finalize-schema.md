# ADR-001 Finalize schema for job_queue table

## Status

Accepted (2026-12-23)

## Context

`core` will receive jobs to be enqueued. Each job will have a `job_type` and its `job_payload`.
Both are client provided values and their validation/schema needs to be decided.

## Decision

`job_type` is a string with length between 1 and 36.
`job_payload` is a string and will be stored as `jsonb` in the table. Client will handle serialization/deserialization.
This way, the `core` module does not need to depend on Jackson.

## Consequences

- A `job_type` not following the length will be rejected.
- Client will have to handle serialization/deserialization of `job_payload`.
