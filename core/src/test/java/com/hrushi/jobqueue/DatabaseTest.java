package com.hrushi.jobqueue;

import org.testcontainers.postgresql.PostgreSQLContainer;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;

abstract class DatabaseTest {
    protected void applySchema(PostgreSQLContainer postgreSQLContainer) throws IOException, SQLException {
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
