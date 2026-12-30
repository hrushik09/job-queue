# ADR-009 Allow concurrent workers for a job type

## Status

Accepted (2026-12-30)

## Context

Currently, client creates a single worker and it runs jobs sequentially.
We need to allow concurrent workers so multiple jobs can be run in parallel.

A worker already receives the job types is it responsible for.
Now, multiple workers can receive the same job type.
If a worker claims a job for running it, other workers should not block waiting for that job.
A job should be claimed by only one worker.

## Decision

Postgres provides `select ... for update skip locked` for situations like this.
`for update` locks the returned rows till transaction commits or rolls back.
`skip locked` skips rows locked by other workers and moves ahead.
We reject `nowait` (query fails) and plain `for update` (workers block on the same job). 

This simple approach will need to hold the transaction open while handler runs.
So, the claim should happen by worker updating the status to 'IN_PROGRESS' in the same statement.

Now, worker query for 'PENDING' jobs, lock their rows while status is updated to 'IN_PROGRESS' and then close this short transaction.
This does not clash with other workers because of `skip locked`.

## Consequences

- As multiple workers can run the same job type, it is client's responsibility to pass the same handler to all workers.
