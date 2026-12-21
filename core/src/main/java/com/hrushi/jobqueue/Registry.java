package com.hrushi.jobqueue;

import java.util.Map;

class Registry {
    private final Map<String, Handler> handlers;

    Registry(Map<String, Handler> handlers) {
        this.handlers = handlers;
    }

    Handler handlerFor(String jobType) {
        return handlers.get(jobType);
    }
}
