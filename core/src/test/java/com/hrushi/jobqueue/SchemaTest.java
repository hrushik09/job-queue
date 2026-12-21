package com.hrushi.jobqueue;

import org.junit.jupiter.api.Test;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.postgresql.PostgreSQLContainer;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

import static org.assertj.core.api.Assertions.assertThat;

@Testcontainers
class SchemaTest {
    @Container
    PostgreSQLContainer postgreSQLContainer = new PostgreSQLContainer("postgres:18");

    @Test
    void givenEmptyDatabase_whenSchemaApplied_thenJobQueueTableExists() throws SQLException, IOException {
        try (Connection conn = postgreSQLContainer.createConnection("")) {
            String sql;
            try (InputStream in = getClass().getResourceAsStream("/schema.sql")) {
                assertThat(in).isNotNull();
                sql = new String(in.readAllBytes(), StandardCharsets.UTF_8);
                assertThat(sql).isNotEmpty();
            }
            try (Statement st = conn.createStatement()) {
                st.execute(sql);
            }
            try (Statement st = conn.createStatement();
                 ResultSet rs = st.executeQuery("select to_regclass('public.job_queue')")) {
                rs.next();
                String table = rs.getString(1);
                assertThat(table).isEqualTo("job_queue");
            }
        }
    }
}
