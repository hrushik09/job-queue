# ADR-004 Enqueue accepts a Connection from the client

## Status

Accepted (2026-12-26)

## Context

Enqueuing a job needs a JDBC connection.
`core` cannot create this connection itself as it does not know the database connection details.
So, `core` will have to accept a `Connection` or a `DataSource`.
Accepting a `DataSource` will mean creating a new `Connection` in the `enqueue` method, so it cannot participate in the original client transaction.
Passing a `Connection` directly means existing transaction will be used.
A job should be enqueued only if the client transaction is committed.

## Decision

`enqueue` will receive a `Connection` from the client.

## Consequences

- The enqueued job is committed or rolled-back as per the client transaction.
