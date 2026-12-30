# ADR-010 Use virtual threads for workers

## Status 

Accepted (2026-12-30)

## Context

Worker uses a platform daemon thread.
With concurrent workers allowed (ADR-009), each worker will tie up one platform thread.

## Decision

Workers will use virtual threads.

## Consequences

- If handlers mostly wait on I/O, virtual threads are suitable.
- If handlers are CPU-bound, virtual threads will not help much while running the job.
