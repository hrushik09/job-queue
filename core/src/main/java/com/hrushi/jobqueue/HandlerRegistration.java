package com.hrushi.jobqueue;

import java.util.Objects;

public record HandlerRegistration(String jobType, Handler handler) {
    public HandlerRegistration {
        Objects.requireNonNull(jobType, "jobType must not be null");
        Objects.requireNonNull(handler, "handler must not be null");
        if (jobType.isEmpty() || jobType.length() > 36) {
            throw new IllegalArgumentException("jobType length must be [1, 36]");
        }
    }
}
