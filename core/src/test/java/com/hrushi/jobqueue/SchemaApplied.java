package com.hrushi.jobqueue;

import org.junit.jupiter.api.BeforeEach;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;

import static org.assertj.core.api.Assertions.assertThat;

abstract class SchemaApplied extends Database {
    @BeforeEach
    void applySchema() throws IOException, SQLException {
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
    }

    protected long enqueue(String type, String payload) throws SQLException {
        try (Connection conn = postgreSQLContainer.createConnection("")) {
            conn.setAutoCommit(false);
            JobQueue jobQueue = new JobQueue();
            long id = jobQueue.enqueue(conn, type, payload);
            conn.commit();
            return id;
        }
    }
}
