# Todos

- [x] Decide table schema
- [x] Handler registry
- [ ] Use `enqueue` to add a row
  - [x] `enqueue` accepts a `Connection` from client, so the job commits or rolls back with the transaction
  - [x] reject a `Connection` if it has auto-commit on
  - [x] validate jobType length
  - [x] enqueue checks insert returns 1 row
  - [x] enqueue's exceptions rethrown?
  - [ ] fix status in ADRs 2 and 3
  - [ ] add ADRs for this branch, if any
- [ ] Worker thread polls the table every second, processes a row and marks it done
