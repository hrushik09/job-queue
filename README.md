# Job Queue

Working skeleton implementation to be thrown away later.

start postgres with
`docker run -d --name jq-postgres -p 5432:5432 -e POSTGRES_USER=postgres -e POSTGRES_PASSWORD=dummy -e POSTGRES_DB=job_queue postgres:18`

run with
`./mvnw -pl core -am install` to install core to ~/.m2

`./mvnw -pl demo spring-boot:run` to run demo with core from ~/.m2
