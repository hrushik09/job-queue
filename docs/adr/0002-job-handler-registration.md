# ADR-002 Registering job handlers

## Status

Proposed (2026-12-23)

## Context

`core` needs to know how to process the enqueued job. The client provides this via job handlers.
Each handler will also have to specify the job type it is valid for.

## Decision

`core` provides `Handler` as a functional interface and clients can implement it per job type.
`core` also provides `HandlerRegistration` which specifies the job type and handler mapping.
Client creates a `List<HandlerRegistration>` and provides to `core`.
`core` rejects the list if duplicate job types are found.

Rejected:
- `Handler` with its own `String jobType()` method as then `Handler` is not a functional
interface anymore.
- Spring can key a handler bean by its name and that can be the job type but this also
means any change in bean name changes the job type.

## Consequences

- `Handler` is a functional interface so it can be defined as a lambda expression.
