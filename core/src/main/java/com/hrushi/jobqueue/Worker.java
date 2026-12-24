package com.hrushi.jobqueue;

import java.util.List;

public class Worker {
    private final Registry registry;

    public Worker(List<HandlerRegistration> registrations) {
        this.registry = new Registry(registrations);
    }
}
