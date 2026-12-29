package com.hrushi.jobqueue;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ThreadFactory;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

public class Worker {
    private static final Logger log = LoggerFactory.getLogger(Worker.class);
    private final Registry registry;
    private final DataSource dataSource;
    private ScheduledExecutorService poller = null;
    private final AtomicInteger pollCount = new AtomicInteger(0);

    public Worker(List<HandlerRegistration> registrations, DataSource dataSource) {
        this.registry = new Registry(registrations);
        this.dataSource = dataSource;
    }

    public void start() {
        log.info("starting worker");
        if (poller != null) {
            return;
        }
        ThreadFactory factory = Thread.ofPlatform().name("job-poller").daemon(true).factory();
        poller = Executors.newSingleThreadScheduledExecutor(factory);
        poller.scheduleWithFixedDelay(this::processJobs, 1, 1, TimeUnit.SECONDS);
    }

    public void stop() {
        log.info("stopping worker");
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
            log.info("worker stopped");
        } catch (InterruptedException e) {
            poller.shutdownNow();
            Thread.currentThread().interrupt();
        } finally {
            poller = null;
        }
    }

    private void processJobs() {
        log.info("polling {}", pollCount.incrementAndGet());
        List<PolledJob> polledJobs = pollJobs();
        if (polledJobs.isEmpty()) {
            return;
        }
        log.info("processing");
        for (PolledJob polledJob : polledJobs) {
            try (Connection conn = dataSource.getConnection()) {
                if (!updateStatus(conn, "PENDING", "IN_PROGRESS", polledJob.id())) {
                    continue;
                }
                log.info("marked in progress");
                Handler handler = registry.handlerFor(polledJob.jobType());
                try {
                    handler.handle(polledJob.jobPayload());
                    updateStatus(conn, "IN_PROGRESS", "DONE", polledJob.id());
                    log.info("marked done");
                } catch (Exception e) {
                    updateStatus(conn, "IN_PROGRESS", "FAILED", polledJob.id());
                }
            } catch (SQLException e) {
                log.error("error while processing job {}", polledJob.id(), e);
            }
        }
    }

    private boolean updateStatus(Connection conn, String previousStatus, String updatedStatus, long id) throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement("update job_queue set status = ? where id = ? and status = ?")) {
            ps.setString(1, updatedStatus);
            ps.setLong(2, id);
            ps.setString(3, previousStatus);
            int rowsUpdated = ps.executeUpdate();
            if (rowsUpdated != 1) {
                if ("IN_PROGRESS".equals(updatedStatus)) {
                    log.error("expected 1 row, got {}. skipping this job for this poll", rowsUpdated);
                } else {
                    log.error("expected 1 row, got {}. this job will be stuck in IN_PROGRESS status", rowsUpdated);
                }
                return false;
            }
            return true;
        }
    }

    private List<PolledJob> pollJobs() {
        try (Connection conn = dataSource.getConnection()) {
            String sql = """
                    select id, job_type, job_payload
                    from job_queue
                    where status = 'PENDING' and job_type = any (?)
                    order by id
                    limit 10
                    """;
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setArray(1, conn.createArrayOf("text", registry.registeredJobTypes()));
                try (ResultSet rs = ps.executeQuery()) {
                    List<PolledJob> polledJobs = new ArrayList<>();
                    while (rs.next()) {
                        polledJobs.add(new PolledJob(rs.getLong("id"),
                                rs.getString("job_type"), rs.getString("job_payload")));
                    }
                    return polledJobs;
                }
            }
        } catch (SQLException e) {
            log.error("error while polling jobs, abandoning this poll attempt", e);
            return List.of();
        }
    }
}
