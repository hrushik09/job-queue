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
            Handler previousHandler = handlers.putIfAbsent(registration.type(), registration.handler());
            if (previousHandler != null) {
                throw new IllegalArgumentException("type '" + registration.type() + "' is present more than once");
            }
        }
        this.map = Map.copyOf(handlers);
        this.jobsTypes = handlers.keySet().toArray(String[]::new);
    }

    Handler handlerFor(String type) {
        Objects.requireNonNull(type, "type must not be null");
        Handler handler = map.get(type);
        if (handler == null) {
            throw new HandlerNotFoundException(type);
        }
        return handler;
    }

    String[] registeredTypes() {
        return jobsTypes;
    }
}
