package com.hrushi.jobqueue;

public class HandlerNotFoundException extends RuntimeException {
    HandlerNotFoundException(String type) {
        super("no handler found for type '" + type + "'");
    }
}
