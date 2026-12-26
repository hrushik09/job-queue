# ADR-005 Connection with auto-commit on is rejected

## Status

Accepted (2026-12-26)

## Context

The `Connection` accepted by `enqueue` can have its auto-commit flag set as true or false.
A `Connection` with auto-commit on defeats the whole purpose of committing the job only if the transaction is committed.

## Decision

`Connection` with auto-commit on will be rejected by `enqueue` and `AutoCommitConnectionRejectedException` exception will be thrown which should be handled by client.

## Consequences

- Clients will have to set auto-commit off for the `Connection`.
