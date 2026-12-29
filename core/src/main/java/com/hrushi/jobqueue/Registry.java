package com.hrushi.jobqueue;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

class Registry {
    private final Map<String, Handler> map;
    private final String[] jobsTypes;

    Registry(List<HandlerRegistration> registrations) {
        Map<String, Handler> handlers = new HashMap<>();
        for (HandlerRegistration registration : registrations) {
            Handler previousHandler = handlers.putIfAbsent(registration.jobType(), registration.handler());
            if (previousHandler != null) {
                throw new IllegalArgumentException("jobType '" + registration.jobType() + "' is present more than once");
            }
        }
        this.map = Map.copyOf(handlers);
        this.jobsTypes = handlers.keySet().toArray(String[]::new);
    }

    Handler handlerFor(String jobType) {
        Objects.requireNonNull(jobType, "jobType must not be null");
        Handler handler = map.get(jobType);
        if (handler == null) {
            throw new HandlerNotFoundException(jobType);
        }
        return handler;
    }

    String[] registeredJobTypes() {
        return jobsTypes;
    }
}
