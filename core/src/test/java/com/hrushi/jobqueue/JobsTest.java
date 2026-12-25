package com.hrushi.jobqueue;

import org.json.JSONException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.skyscreamer.jsonassert.JSONAssert;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.postgresql.PostgreSQLContainer;

import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@Testcontainers
class JobsTest extends DatabaseTest {
    @Container
    PostgreSQLContainer postgreSQLContainer = new PostgreSQLContainer("postgres:18");

    @Test
    void givenJobEnqueuedForTransactionInProgress_whenTransactionCommitted_thenJobIsCommittedToo() throws SQLException, IOException, JSONException {
        applySchema(postgreSQLContainer);
        Jobs jobs = new Jobs();
        long id;
        try (Connection conn = postgreSQLContainer.createConnection("")) {
            conn.setAutoCommit(false);
            id = jobs.enqueue(conn, "enqueued", """
                    {"name": "John Doe"}
                    """);
            conn.commit();
        }
        try (Connection conn = postgreSQLContainer.createConnection("")) {
            try (PreparedStatement ps = conn.prepareStatement("select job_type, job_payload::text from job_queue where id = ?")) {
                ps.setLong(1, id);
                try (ResultSet rs = ps.executeQuery()) {
                    assertThat(rs.next()).isTrue();
                    assertThat(rs.getString("job_type")).isEqualTo("enqueued");
                    JSONAssert.assertEquals("""
                            {"name": "John Doe"}
                            """, rs.getString("job_payload"), true);
                    assertThat(rs.next()).isFalse();
                }
            }
        }
    }

    @Test
    void givenJobEnqueuedForTransactionInProgress_whenTransactionIsRolledBack_thenJobIsRolledBackToo() throws SQLException, IOException {
        applySchema(postgreSQLContainer);
        Jobs jobs = new Jobs();
        long id;
        try (Connection conn = postgreSQLContainer.createConnection("")) {
            conn.setAutoCommit(false);
            id = jobs.enqueue(conn, "rolledback", """
                    {"value": "dummy"}
                    """);
            conn.rollback();
        }
        try (Connection conn = postgreSQLContainer.createConnection("")) {
            try (PreparedStatement ps = conn.prepareStatement("select job_type, job_payload::text from job_queue where id = ?")) {
                ps.setLong(1, id);
                try (ResultSet rs = ps.executeQuery()) {
                    assertThat(rs.next()).isFalse();
                }
            }
        }
    }

    @Test
    void givenConnectionWithAutoCommitOn_whenJobEnqueued_thenRejected() throws SQLException, IOException {
        applySchema(postgreSQLContainer);
        Jobs jobs = new Jobs();
        try (Connection conn = postgreSQLContainer.createConnection("")) {
            conn.setAutoCommit(true);
            assertThatThrownBy(() -> jobs.enqueue(conn, "reject", """
                    {"value": "dummy"}
                    """))
                    .isInstanceOf(AutoCommitConnectionRejectedException.class)
                    .hasMessage("connection is rejected because is has auto-commit on");
        }
    }

    @ParameterizedTest
    @ValueSource(ints = {0, 37})
    void givenJobTypeLengthOutsideRange_whenEnqueued_thenRejected(int length) throws SQLException, IOException {
        applySchema(postgreSQLContainer);
        Jobs jobs = new Jobs();
        try (Connection conn = postgreSQLContainer.createConnection("")) {
            conn.setAutoCommit(false);
            assertThatThrownBy(() -> jobs.enqueue(conn, "a".repeat(length), "{}"))
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessage("jobType length must be [1, 36]");
        }
    }
}
