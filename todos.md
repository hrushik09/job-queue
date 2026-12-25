# Todos

- [x] Decide table schema
- [x] Handler registry
- [ ] Use `enqueue` to add a row
  - [ ] `enqueue` accepts a `Connection` from client, so the job commits or rolls back with the transaction
  - [ ] reject a `Connection` if it has auto-commit on
- [ ] Worker thread polls the table every second, processes a row and marks it done
