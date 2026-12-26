# ADR-006 Enqueue propagates SQL exceptions

## Status

Accepted (2026-12-26)

## Context

The operations in `enqueue` can throw `SQLException` if a database access error occurs or a closed `Connection` was received.
The `enqueue` method itself is not equipped to handle these database related failures as it did not create the `Connection`.

## Decision

`enqueue` will propagate the `SQLException` it encounters and clients will handle it as per their needs.

## Consequences

- `core` cannot retry the enqueue operation itself.
