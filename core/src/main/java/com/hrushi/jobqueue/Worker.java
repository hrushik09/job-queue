package com.hrushi.jobqueue;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Map;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

public class Worker {
    private static final Logger log = LoggerFactory.getLogger(Worker.class);
    private final Registry registry;
    private final DataSource dataSource;
    private ScheduledExecutorService executorService;

    public Worker(Map<String, Handler> handlers, DataSource dataSource) {
        this.registry = new Registry(handlers);
        this.dataSource = dataSource;
    }

    public void start() {
        log.info("starting worker");
        executorService = Executors.newSingleThreadScheduledExecutor();
        executorService.scheduleWithFixedDelay(this::poll, 1, 1, TimeUnit.SECONDS);
    }

    public void stop() {
        log.info("stopping worker");
        if (executorService == null) {
            return;
        }
        executorService.shutdown();
        try {
            if (!executorService.awaitTermination(5, TimeUnit.SECONDS)) {
                executorService.shutdownNow();
                if (!executorService.awaitTermination(5, TimeUnit.SECONDS)) {
                    log.error("executor service did not terminate");
                }
            }
        } catch (InterruptedException e) {
            executorService.shutdownNow();
            Thread.currentThread().interrupt();
        }
    }

    void poll() {
        try (Connection conn = dataSource.getConnection()) {
            try (PreparedStatement ps = conn.prepareStatement("""
                    select id, job_type, job_payload
                    from job_queue
                    where status = 'PENDING'
                    order by id
                    """)) {
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        long id = rs.getLong("id");
                        String jobType = rs.getString("job_type");
                        String jobPayload = rs.getString("job_payload");
                        try (PreparedStatement ups = conn.prepareStatement("""
                                update job_queue
                                set status = 'IN_PROGRESS'
                                where id = ?
                                """)) {
                            ups.setLong(1, id);
                            ups.executeUpdate();
                        }
                        Handler handler = registry.handlerFor(jobType);
                        if (handler == null) {
                            log.error("no handler found for id {}", id);
                            try (PreparedStatement ups = conn.prepareStatement("""
                                update job_queue
                                set status = 'FAILED'
                                where id = ?
                                """)) {
                                ups.setLong(1, id);
                                ups.executeUpdate();
                            }
                            continue;
                        }
                        handler.handle(jobPayload);
                        try (PreparedStatement ups = conn.prepareStatement("""
                                update job_queue
                                set status = 'DONE'
                                where id = ?
                                """)) {
                            ups.setLong(1, id);
                            ups.executeUpdate();
                        }
                    }
                }
            }
        } catch (SQLException e) {
            log.error("error during poll: {}", e.getMessage());
        }
    }
}
