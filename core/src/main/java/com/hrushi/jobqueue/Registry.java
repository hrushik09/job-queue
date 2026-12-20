package com.hrushi.jobqueue;

import java.util.Map;

class Registry {
    private final Map<String, Handler> map;

    Registry(Map<String, Handler> map) {
        this.map = map;
    }
}
