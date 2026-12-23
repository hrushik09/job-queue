# ADR-003 Worker has a list of handlers

## Status

Proposed (2026-12-23)

## Context

Worker needs to know the handlers it has.

## Decision

A client provides a list of `HandlerRegistration` to a worker. The worker only polls for jobs
whose job types are present in this list.

## Consequences

- An enqueued job with a job type not provided to any worker will stay 'PENDING' forever.
This is expected behavior and the job will be shown on a monitoring dashboard instead
of being marked 'FAILED' because no handler exists yet.
- A slow, time-consuming job can be put on a separate worker so it does not affect other fast jobs.
