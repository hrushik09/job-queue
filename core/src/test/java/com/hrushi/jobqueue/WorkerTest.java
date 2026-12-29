package com.hrushi.jobqueue;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.postgresql.ds.PGSimpleDataSource;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.*;
import java.time.Duration;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

import static org.assertj.core.api.Assertions.assertThat;
import static org.awaitility.Awaitility.await;

class WorkerTest extends SchemaApplied {
    private static final Logger log = LoggerFactory.getLogger(WorkerTest.class);
    private PGSimpleDataSource dataSource;

    @BeforeEach
    void setUp() {
        dataSource = new PGSimpleDataSource();
        dataSource.setURL(postgreSQLContainer.getJdbcUrl());
        dataSource.setUser(postgreSQLContainer.getUsername());
        dataSource.setPassword(postgreSQLContainer.getPassword());
    }

    @Test
    void givenWorkerNotYetStarted_whenStart_thenPollerThreadIsPresent() {
        Worker worker = new Worker(List.of(), dataSource);
        worker.start();
        assertThat(Thread.getAllStackTraces().keySet())
                .extracting(Thread::getName)
                .contains("job-poller");
        worker.stop();
    }

    @Test
    void givenStartedWorker_whenStop_thenPollerThreadIsAbsent() {
        Worker worker = new Worker(List.of(), dataSource);
        worker.start();
        worker.stop();
        assertThat(Thread.getAllStackTraces().keySet())
                .extracting(Thread::getName)
                .doesNotContain("job-poller");
    }

    @Test
    void givenSimpleEnqueuedJob_whenPolled_thenJobGoesInProgressThenDone() throws SQLException, InterruptedException {
        CountDownLatch jobIsInProgress = new CountDownLatch(1);
        CountDownLatch inProgressStatusAsserted = new CountDownLatch(1);
        Handler handler = s -> {
            jobIsInProgress.countDown();
            log.info("hello {}", s);
            try {
                assertThat(inProgressStatusAsserted.await(1, TimeUnit.SECONDS)).isTrue();
            } catch (InterruptedException e) {
                throw new RuntimeException(e);
            }
        };
        Worker worker = new Worker(List.of(new HandlerRegistration("greet", handler)), dataSource);
        worker.start();
        Jobs jobs = new Jobs();
        long id;
        try (Connection conn = postgreSQLContainer.createConnection("")) {
            conn.setAutoCommit(false);
            id = jobs.enqueue(conn, "greet", """
                    {"name": "John Doe"}
                    """);
            conn.commit();
        }
        assertThat(jobIsInProgress.await(2, TimeUnit.SECONDS)).isTrue();
        try (Connection conn = postgreSQLContainer.createConnection("")) {
            try (PreparedStatement ps = conn.prepareStatement("select status from job_queue where id = ?")) {
                ps.setLong(1, id);
                try (ResultSet rs = ps.executeQuery()) {
                    assertThat(rs.next()).isTrue();
                    assertThat(rs.getString("status")).isEqualTo("IN_PROGRESS");
                }
            }
        }
        inProgressStatusAsserted.countDown();
        await().atMost(Duration.ofSeconds(4))
                .untilAsserted(() -> {
                    try (Connection conn = postgreSQLContainer.createConnection("")) {
                        try (PreparedStatement ps = conn.prepareStatement("select status from job_queue where id = ?")) {
                            ps.setLong(1, id);
                            try (ResultSet rs = ps.executeQuery()) {
                                assertThat(rs.next()).isTrue();
                                assertThat(rs.getString("status")).isEqualTo("DONE");
                            }
                        }
                    }
                });
        worker.stop();
    }

    @Test
    void givenSimpleEnqueuedJob_whenPolled_thenJobHandlerActuallyRuns() throws SQLException {
        AtomicInteger handlerRan = new AtomicInteger(0);
        Handler handler = _ -> handlerRan.incrementAndGet();
        Worker worker = new Worker(List.of(new HandlerRegistration("greet", handler)), dataSource);
        worker.start();
        Jobs jobs = new Jobs();
        try (Connection conn = postgreSQLContainer.createConnection("")) {
            conn.setAutoCommit(false);
            jobs.enqueue(conn, "greet", """
                    {"name": "John Doe"}
                    """);
            conn.commit();
        }
        await().atMost(Duration.ofSeconds(2))
                .untilAsserted(() -> assertThat(handlerRan.get()).isEqualTo(1));
        worker.stop();
    }

    @Test
    void givenEnqueuedJobThatThrows_whenPolled_thenJobGoesInProgressThenFailed() throws SQLException, InterruptedException {
        CountDownLatch jobIsInProgress = new CountDownLatch(1);
        CountDownLatch inProgressStatusAsserted = new CountDownLatch(1);
        Handler handler = s -> {
            jobIsInProgress.countDown();
            log.info("deliberate throw {}", s);
            try {
                assertThat(inProgressStatusAsserted.await(1, TimeUnit.SECONDS)).isTrue();
            } catch (InterruptedException e) {
                throw new RuntimeException(e);
            }
            throw new RuntimeException("deliberate throw");
        };
        Worker worker = new Worker(List.of(new HandlerRegistration("greet", handler)), dataSource);
        worker.start();
        Jobs jobs = new Jobs();
        long id;
        try (Connection conn = postgreSQLContainer.createConnection("")) {
            conn.setAutoCommit(false);
            id = jobs.enqueue(conn, "greet", """
                    {"name": "John Doe"}
                    """);
            conn.commit();
        }
        assertThat(jobIsInProgress.await(2, TimeUnit.SECONDS)).isTrue();
        try (Connection conn = postgreSQLContainer.createConnection("")) {
            try (PreparedStatement ps = conn.prepareStatement("select status from job_queue where id = ?")) {
                ps.setLong(1, id);
                try (ResultSet rs = ps.executeQuery()) {
                    assertThat(rs.next()).isTrue();
                    assertThat(rs.getString("status")).isEqualTo("IN_PROGRESS");
                }
            }
        }
        inProgressStatusAsserted.countDown();
        await().atMost(Duration.ofSeconds(4))
                .untilAsserted(() -> {
                    try (Connection conn = postgreSQLContainer.createConnection("")) {
                        try (PreparedStatement ps = conn.prepareStatement("select status from job_queue where id = ?")) {
                            ps.setLong(1, id);
                            try (ResultSet rs = ps.executeQuery()) {
                                assertThat(rs.next()).isTrue();
                                assertThat(rs.getString("status")).isEqualTo("FAILED");
                            }
                        }
                    }
                });
        worker.stop();
    }

    @Test
    void givenEnqueuedJobWithNoHandlers_whenPolled_thenJobIsNotClaimed() throws SQLException {
        Worker worker = new Worker(List.of(), dataSource);
        worker.start();
        Jobs jobs = new Jobs();
        long id;
        try (Connection conn = postgreSQLContainer.createConnection("")) {
            conn.setAutoCommit(false);
            id = jobs.enqueue(conn, "greet", """
                    {"name": "John Doe"}
                    """);
            conn.commit();
        }
        await().during(Duration.ofSeconds(4))
                .atMost(Duration.ofSeconds(5))
                .untilAsserted(() -> {
                    try (Connection conn = postgreSQLContainer.createConnection("")) {
                        try (PreparedStatement ps = conn.prepareStatement("select status from job_queue where id = ?")) {
                            ps.setLong(1, id);
                            try (ResultSet rs = ps.executeQuery()) {
                                assertThat(rs.next()).isTrue();
                                assertThat(rs.getString("status")).isEqualTo("PENDING");
                            }
                        }
                    }
                });
        worker.stop();
    }

    @Test
    void givenJobEnqueuedInRolledBackTransaction_whenPolled_thenIsNotClaimed() throws SQLException {
        Worker worker = new Worker(List.of(), dataSource);
        worker.start();
        Jobs jobs = new Jobs();
        try (Connection conn = postgreSQLContainer.createConnection("")) {
            conn.setAutoCommit(false);
            jobs.enqueue(conn, "greet", """
                    {"name": "John Doe"}
                    """);
            conn.rollback();
        }
        await().during(Duration.ofSeconds(4))
                .atMost(Duration.ofSeconds(5))
                .untilAsserted(() -> {
                    try (Connection conn = postgreSQLContainer.createConnection("")) {
                        try (Statement st = conn.createStatement()) {
                            try (ResultSet rs = st.executeQuery("select count(*) from job_queue")) {
                                assertThat(rs.next()).isTrue();
                                assertThat(rs.getLong(1)).isEqualTo(0);
                            }
                        }
                    }
                });
        worker.stop();
    }

    @Test
    void givenEnqueuedJob_whenExecutedOnce_thenIsNotClaimedAgain() throws SQLException {
        Handler handler = s -> log.info("hello {}", s);
        Worker worker = new Worker(List.of(new HandlerRegistration("greet", handler)), dataSource);
        worker.start();
        Jobs jobs = new Jobs();
        long id;
        try (Connection conn = postgreSQLContainer.createConnection("")) {
            conn.setAutoCommit(false);
            id = jobs.enqueue(conn, "greet", """
                    {"name": "John Doe"}
                    """);
            conn.commit();
        }
        await().atMost(Duration.ofSeconds(2))
                .untilAsserted(() -> {
                    try (Connection conn = postgreSQLContainer.createConnection("")) {
                        try (PreparedStatement ps = conn.prepareStatement("select status from job_queue where id = ?")) {
                            ps.setLong(1, id);
                            try (ResultSet rs = ps.executeQuery()) {
                                assertThat(rs.next()).isTrue();
                                assertThat(rs.getString("status")).isEqualTo("DONE");
                            }
                        }
                    }
                });
        await().during(Duration.ofSeconds(4))
                .atMost(Duration.ofSeconds(5))
                .untilAsserted(() -> {
                    try (Connection conn = postgreSQLContainer.createConnection("")) {
                        try (PreparedStatement ps = conn.prepareStatement("select status from job_queue where id = ?")) {
                            ps.setLong(1, id);
                            try (ResultSet rs = ps.executeQuery()) {
                                assertThat(rs.next()).isTrue();
                                assertThat(rs.getString("status")).isEqualTo("DONE");
                            }
                        }
                    }
                });
        worker.stop();
    }

    @Test
    void givenEnqueuedJobThatThrows_whenPolled_thenOtherJobsAreNotAffected() throws SQLException {
        Handler throwingHandler = s -> {
            log.info("deliberate throw {}", s);
            throw new RuntimeException("deliberate throw");
        };
        Handler normalHandler = s -> log.info("hello {}", s);
        Worker worker = new Worker(List.of(new HandlerRegistration("throw", throwingHandler), new HandlerRegistration("normal", normalHandler)), dataSource);
        worker.start();
        Jobs jobs = new Jobs();
        long idForThrow;
        try (Connection conn = postgreSQLContainer.createConnection("")) {
            conn.setAutoCommit(false);
            idForThrow = jobs.enqueue(conn, "throw", """
                    {"name": "John Doe"}
                    """);
            conn.commit();
        }
        long idForNormal;
        try (Connection conn = postgreSQLContainer.createConnection("")) {
            conn.setAutoCommit(false);
            idForNormal = jobs.enqueue(conn, "normal", """
                    {"name": "Jane Doe"}
                    """);
            conn.commit();
        }
        await().atMost(Duration.ofSeconds(2))
                .untilAsserted(() -> {
                    try (Connection conn = postgreSQLContainer.createConnection("")) {
                        try (PreparedStatement ps = conn.prepareStatement("select id, status from job_queue where id = any (?) order by id")) {
                            ps.setArray(1, conn.createArrayOf("bigint", new Long[]{idForThrow, idForNormal}));
                            try (ResultSet rs = ps.executeQuery()) {
                                assertThat(rs.next()).isTrue();
                                assertThat(rs.getLong("id")).isEqualTo(idForThrow);
                                assertThat(rs.getString("status")).isEqualTo("FAILED");
                                assertThat(rs.next()).isTrue();
                                assertThat(rs.getLong("id")).isEqualTo(idForNormal);
                                assertThat(rs.getString("status")).isEqualTo("DONE");
                            }
                        }
                    }
                });
        worker.stop();
    }
}
