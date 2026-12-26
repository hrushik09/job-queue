package com.hrushi.jobqueue;

public class AutoCommitConnectionRejectedException extends RuntimeException {
    AutoCommitConnectionRejectedException() {
        super("connection is rejected because is has auto-commit on");
    }
}
