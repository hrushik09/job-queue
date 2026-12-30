# Todos

If an exception occurs in `handle`, worker marks the job status as 'FAILED' but does not log or report the exception.
Worker can just log the error message but client should have a way of providing an error handler.
