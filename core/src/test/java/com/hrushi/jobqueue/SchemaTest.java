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
                try (ResultSet rs = st.executeQuery("select to_regclass('public.job_queue') as table_name")) {
                    assertThat(rs.next()).isTrue();
                    assertThat(rs.getString("table_name")).isEqualTo("job_queue");
                    assertThat(rs.next()).isFalse();
                }
            }
        }
    }

    @ParameterizedTest
    @ValueSource(ints = {0, 37})
    void givenJobTypeLengthOutsideRange_whenInserted_thenRejected(int length) throws IOException, SQLException {
        applySchema();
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
        applySchema();
        long id;
        try (Connection conn = postgreSQLContainer.createConnection("")) {
            try (Statement st = conn.createStatement()) {
                try (ResultSet rs = st.executeQuery("insert into job_queue (job_type, job_payload) values ('test', '{}'::jsonb) returning id")) {
                    assertThat(rs.next()).isTrue();
                    id = rs.getLong(1);
                }
            }
        }
        try (Connection conn = postgreSQLContainer.createConnection("")) {
            try (PreparedStatement ps = conn.prepareStatement("select status from job_queue where id = ?")) {
                ps.setLong(1, id);
                try (ResultSet rs = ps.executeQuery()) {
                    assertThat(rs.next()).isTrue();
                    assertThat(rs.getString("status")).isEqualTo("PENDING");
                }
            }
        }
    }

    private void applySchema() throws IOException, SQLException {
        String sql;
        try (InputStream in = getClass().getResourceAsStream("/schema.sql")) {
            sql = new String(in.readAllBytes(), StandardCharsets.UTF_8);
        }
        try (Connection conn = postgreSQLContainer.createConnection("")) {
            try (Statement st = conn.createStatement()) {
                st.execute(sql);
            }
        }
    }
}
