package com.hrushi.jobqueue;

import org.junit.jupiter.api.Test;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.postgresql.PostgreSQLContainer;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import static org.assertj.core.api.Assertions.assertThat;

@Testcontainers
class SchemaTest {
    @Container
    static PostgreSQLContainer postgreSQLContainer = new PostgreSQLContainer("postgres:18");

    @Test
    void givenSchemaLocation_whenRead_thenSuccess() throws IOException {
        try (InputStream in = getClass().getResourceAsStream("/schema.sql")) {
            assertThat(in).isNotNull();
            String sql = new String(in.readAllBytes(), StandardCharsets.UTF_8);
            assertThat(sql).isNotEmpty();
        }
    }

    @Test
    void givenSchema_whenApplied_thenSuccess() throws SQLException, IOException {
        try (Connection conn = postgreSQLContainer.createConnection("")) {
            String sql;
            try (InputStream in = getClass().getResourceAsStream("/schema.sql")) {
                sql = new String(in.readAllBytes(), StandardCharsets.UTF_8);
            }
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.executeUpdate();
            }
            try (PreparedStatement ps = conn.prepareStatement("select to_regclass('public.job_queue')")) {
                try (ResultSet rs = ps.executeQuery()) {
                    rs.next();
                    String table = rs.getString(1);
                    assertThat(table).isEqualTo("job_queue");
                }
            }
        }
    }
}
