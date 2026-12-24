package com.hrushi.jobqueue;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

class Registry {
    private final Map<String, Handler> map;

    Registry(List<HandlerRegistration> registrations) {
        map = new HashMap<>();
        for (HandlerRegistration registration : registrations) {
            Handler previousHandler = map.putIfAbsent(registration.jobType(), registration.handler());
            if (previousHandler != null) {
                throw new IllegalArgumentException("jobType '" + registration.jobType() + "' is present more than once");
            }
        }
    }

    Handler handlerFor(String jobType) {
        return map.get(jobType);
    }
}
