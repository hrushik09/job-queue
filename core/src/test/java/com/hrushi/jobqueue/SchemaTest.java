package com.hrushi.jobqueue;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.postgresql.PostgreSQLContainer;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.sql.*;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@Testcontainers
class SchemaTest {
    @Container
    PostgreSQLContainer postgreSQLContainer = new PostgreSQLContainer("postgres:18");

    @Test
    void givenSchemaLocation_whenRead_thenNotEmpty() throws IOException {
        try (InputStream in = getClass().getResourceAsStream("/schema.sql")) {
            assertThat(in).isNotNull();
            String sql = new String(in.readAllBytes(), StandardCharsets.UTF_8);
            assertThat(sql).isNotEmpty();
        }
    }

    @Test
    void givenSchema_whenApplied_thenTableExists() throws IOException, SQLException {
        String sql;
        try (InputStream in = getClass().getResourceAsStream("/schema.sql")) {
            sql = new String(in.readAllBytes(), StandardCharsets.UTF_8);
        }
        try (Connection conn = postgreSQLContainer.createConnection("")) {
            try (Statement st = conn.createStatement()) {
                st.execute(sql);
            }
        }
        try (Connection conn = postgreSQLContainer.createConnection("")) {
            try (Statement st = conn.createStatement()) {
                ResultSet rs = st.executeQuery("select to_regclass('public.job_queue')");
                rs.next();
                String tableName = rs.getString(1);
                assertThat(tableName).isEqualTo("job_queue");
            }
        }
    }

    @ParameterizedTest
    @ValueSource(ints = {0, 37})
    void givenJobTypeLengthOutsideRange_whenInserted_thenRejected(int length) throws IOException, SQLException {
        String sql;
        try (InputStream in = getClass().getResourceAsStream("/schema.sql")) {
            sql = new String(in.readAllBytes(), StandardCharsets.UTF_8);
        }
        try (Connection conn = postgreSQLContainer.createConnection("")) {
            try (Statement st = conn.createStatement()) {
                st.execute(sql);
            }
        }
        try (Connection conn = postgreSQLContainer.createConnection("")) {
            try (PreparedStatement ps = conn.prepareStatement("insert into job_queue (job_type, job_payload) values (?, '{}'::jsonb)")) {
                ps.setString(1, "a".repeat(length));
                assertThatThrownBy(ps::executeUpdate)
                        .isInstanceOf(SQLException.class)
                        .hasMessageContaining("ck_job_queue_job_type_range");
            }
        }
    }

    @Test
    void givenJob_whenInserted_thenStatusIsPending() throws IOException, SQLException {
        String sql;
        try (InputStream in = getClass().getResourceAsStream("/schema.sql")) {
            sql = new String(in.readAllBytes(), StandardCharsets.UTF_8);
        }
        try (Connection conn = postgreSQLContainer.createConnection("")) {
            try (Statement st = conn.createStatement()) {
                st.execute(sql);
            }
        }
        long id;
        try (Connection conn = postgreSQLContainer.createConnection("")) {
            try (Statement st = conn.createStatement()) {
                ResultSet rs = st.executeQuery("insert into job_queue (job_type, job_payload) values ('test', '{}'::jsonb) returning id");
                rs.next();
                id = rs.getLong(1);
            }
        }
        try (Connection conn = postgreSQLContainer.createConnection("")) {
            try (PreparedStatement ps = conn.prepareStatement("select status from job_queue where id = ?")) {
                ps.setLong(1, id);
                ResultSet rs = ps.executeQuery();
                rs.next();
                String status = rs.getString(1);
                assertThat(status).isEqualTo("PENDING");
            }
        }
    }
}
