package com.hrushi.jobqueue;

import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

import static org.assertj.core.api.Assertions.assertThat;

class SchemaApplicationTest extends Database {
    @Test
    void givenSchema_whenApplied_thenTableExists() throws IOException, SQLException {
        String sql;
        try (InputStream in = getClass().getResourceAsStream("/schema.sql")) {
            assertThat(in).isNotNull();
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
}
