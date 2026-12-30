# Demo

## How to run locally

Install `core` to local repository first.
`./mvnw -pl core -am clean install`

Run `demo` using Testcontainers to spin up Postgres.
`./mvnw -pl demo spring-boot:test-run`
