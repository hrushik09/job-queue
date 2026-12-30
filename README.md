# Job-Queue

This is a job-queue backed by PostgreSQL. The `core` module is the library and `demo` is a demonstration client using Spring Boot.

`core` uses Java 25 and JDBC without any Spring dependencies.

A client first registers handlers for the job and then enqueues the jobs. A background worker polls the jobs and executes them.

## Schema

Client will provide a string `type` (length between 1 and 36) and a string `payload` (this will be stored as `jsonb`).

The job will have status of 'PENDING' on creation.


## How to run Demo

Check [Demo README](/demo/README.md)
