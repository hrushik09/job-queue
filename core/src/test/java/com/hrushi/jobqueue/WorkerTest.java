package com.hrushi.jobqueue;

import org.junit.jupiter.api.Test;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.postgresql.PostgreSQLContainer;

import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.Duration;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.awaitility.Awaitility.await;

@Testcontainers
class WorkerTest extends DatabaseTest {
    private static final Logger log = LoggerFactory.getLogger(WorkerTest.class);

    @Container
    PostgreSQLContainer postgreSQLContainer = new PostgreSQLContainer("postgres:18");

    @Test
    void givenWorkerNotYetStarted_whenStart_thenPollerThreadIsPresent() {
        Worker worker = new Worker(List.of());
        worker.start();
        assertThat(Thread.getAllStackTraces().keySet())
                .extracting(Thread::getName)
                .contains("job-poller");
    }

    @Test
    void givenStartedWorker_whenStop_thenPollerThreadIsAbsent() {
        Worker worker = new Worker(List.of());
        worker.start();
        worker.stop();
        assertThat(Thread.getAllStackTraces().keySet())
                .extracting(Thread::getName)
                .doesNotContain("job-poller");
    }

    @Test
    void givenSimpleEnqueuedJob_whenPolled_thenJobGoesInProgressThenDone() throws SQLException, IOException {
        Handler handler = s -> {
            try {
                Thread.sleep(Duration.ofSeconds(3));
            } catch (InterruptedException e) {
                throw new RuntimeException(e);
            }
            log.info("hello {}", s);
        };
        Worker worker = new Worker(List.of(new HandlerRegistration("greet", handler)));
        worker.stop();
        applySchema(postgreSQLContainer);
        Jobs jobs = new Jobs();
        long id;
        try (Connection conn = postgreSQLContainer.createConnection("")) {
            conn.setAutoCommit(false);
            id = jobs.enqueue(conn, "greet", """
                    {"name": "John Doe"}
                    """);
            conn.commit();
        }
        await().atMost(Duration.ofSeconds(3))
                .pollInterval(Duration.ofMillis(500))
                .untilAsserted(() -> {
                    try (Connection conn = postgreSQLContainer.createConnection("")) {
                        try (PreparedStatement ps = conn.prepareStatement("select status from job_queue where id = ?")) {
                            ps.setLong(1, id);
                            try (ResultSet rs = ps.executeQuery()) {
                                assertThat(rs.next()).isTrue();
                                assertThat(rs.getString("status")).isEqualTo("IN_PROGRESS");
                            }
                        }
                    }
                });
        await().atMost(Duration.ofSeconds(2))
                .pollInterval(Duration.ofMillis(500))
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
    }

    @Test
    void givenEnqueuedJobThatThrows_whenPolled_thenJobGoesInProgressThenFailed() {
        throw new AssertionError();
    }

    @Test
    void givenEnqueuedJobWithNoHandlers_whenPolled_thenJobIsNotClaimed() {
        throw new AssertionError();
    }

    @Test
    void givenJobEnqueuedInRolledBackTransaction_whenPolled_thenIsNotClaimed() {
        throw new AssertionError();
    }

    @Test
    void givenEnqueuedJob_whenExecutedOnce_thenIsNotClaimedAgain() {
        throw new AssertionError();
    }

    @Test
    void givenEnqueuedJobThatThrows_whenPolled_thenOtherJobsAreNotAffected() {
        throw new AssertionError();
    }
}
