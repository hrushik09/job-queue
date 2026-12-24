package com.hrushi.jobqueue;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

class Registry {
    private final Map<String, Handler> map;

    Registry(List<HandlerRegistration> registrations) {
        Map<String, Handler> handlers = new HashMap<>();
        for (HandlerRegistration registration : registrations) {
            Handler previousHandler = handlers.putIfAbsent(registration.jobType(), registration.handler());
            if (previousHandler != null) {
                throw new IllegalArgumentException("jobType '" + registration.jobType() + "' is present more than once");
            }
        }
        this.map = Map.copyOf(handlers);
    }

    Handler handlerFor(String jobType) {
        return map.get(jobType);
    }
}
