# ADR-008 Rename columns job_type and job_payload

## Status

Accepted (2026-12-29)

## Context

The table name `job_queue` already has `job` prefix, so the columns don't need it.

## Decision

rename `job_type` to `type` and `job_payload` to `payload`.

## Consequences

- As there are no clients for `core` yet, this won't break anything.
