package com.hrushi.jobqueue;

import java.util.Objects;

public record HandlerRegistration(String type, Handler handler) {
    public HandlerRegistration {
        Objects.requireNonNull(type, "type must not be null");
        Objects.requireNonNull(handler, "handler must not be null");
        if (type.isEmpty() || type.length() > 36) {
            throw new IllegalArgumentException("type length must be [1, 36]");
        }
    }
}
