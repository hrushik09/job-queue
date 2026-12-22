# Job-Queue

This is a job-queue backed by PostgreSQL. The `core` module is the library and `demo` is a demonstration client using Spring Boot.

`core` uses Java 25 and JDBC without any Spring dependencies.

A client first registers handlers for the job and then enqueues the jobs. A background worker polls the jobs and executes them.
