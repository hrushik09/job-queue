package com.hrushi.jobqueue;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.sql.DataSource;
import java.util.List;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ThreadFactory;
import java.util.concurrent.TimeUnit;

public class Worker {
    private static final Logger log = LoggerFactory.getLogger(Worker.class);
    private final Registry registry;
    private final DataSource dataSource;
    private ScheduledExecutorService poller = null;

    public Worker(List<HandlerRegistration> registrations, DataSource dataSource) {
        this.registry = new Registry(registrations);
        this.dataSource = dataSource;
    }

    public void start() {
        if (poller != null) {
            return;
        }
        ThreadFactory factory = Thread.ofPlatform().name("job-poller").daemon(true).factory();
        poller = Executors.newSingleThreadScheduledExecutor(factory);
        poller.scheduleWithFixedDelay(this::poll, 1, 1, TimeUnit.SECONDS);
    }

    public void stop() {
        if (poller == null) {
            return;
        }
        poller.shutdown();
        try {
            if (!poller.awaitTermination(5, TimeUnit.SECONDS)) {
                poller.shutdownNow();
                if (!poller.awaitTermination(5, TimeUnit.SECONDS)) {
                    log.error("job-poller pool did not terminate");
                }
            }
        } catch (InterruptedException e) {
            poller.shutdownNow();
            Thread.currentThread().interrupt();
        } finally {
            poller = null;
        }
    }

    private void poll() {

    }
}
