package com.hrushi.jobqueue;

public class HandlerNotFoundException extends RuntimeException {
    HandlerNotFoundException(String jobType) {
        super("no handler found for jobType '" + jobType + "'");
    }
}
