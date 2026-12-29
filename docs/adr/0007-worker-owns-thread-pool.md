# ADR-007 Worker owns the thread pool for polling

## Status

Accepted (2026-12-27)

## Context

Worker needs to poll the `job_queue` table periodically and process the enqueued jobs.
It will need a thread pool for this.
If the client provides the thread pool, it will have to handle the thread pool shutdown which will require knowing when tasks are completed.
Current implementation allows only one worker but in future when multiple workers are allowed, client will have to manage separate pools.
`core` is much more suitable to handle these two issues as it can wait for tasks to be completed and handle multiple workers later.
Worker will need a way to execute the SQL queries for polling.
These queries are not part of any client transactions.

## Decision

Worker will create its own thread pool for polling and processing the jobs.
It will be a scheduled single thread executor.
Worker will also provide `start` and `stop` methods so client can add those to its own lifecycle.
Worker will expect a `DataSource` from client.

## Consequences

- Worker is responsible for handling any exceptions in executing the jobs. Such jobs will be marked as 'FAILED' and not retried at present.
- If any exception occurs while processing a job, Worker will move to the next job.
