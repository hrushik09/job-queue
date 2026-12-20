package com.hrushi.jobqueue;

import java.util.Map;

public class Worker {
    private final Registry registry;

    public Worker(Map<String, Handler> handlers) {
        this.registry = new Registry(handlers);
    }
}
