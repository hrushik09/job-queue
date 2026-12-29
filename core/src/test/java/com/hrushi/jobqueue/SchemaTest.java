package com.hrushi.jobqueue;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.sql.*;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class SchemaTest extends SchemaApplied {
    @ParameterizedTest
    @ValueSource(ints = {0, 37})
    void givenTypeLengthOutsideRange_whenInserted_thenRejected(int length) throws SQLException {
        try (Connection conn = postgreSQLContainer.createConnection("")) {
            try (PreparedStatement ps = conn.prepareStatement("insert into job_queue (type, payload) values (?, '{}'::jsonb)")) {
                ps.setString(1, "a".repeat(length));
                assertThatThrownBy(ps::executeUpdate)
                        .isInstanceOf(SQLException.class)
                        .hasMessageContaining("ck_job_queue_type_range");
            }
        }
    }

    @Test
    void givenJob_whenInserted_thenStatusIsPending() throws SQLException {
        long id;
        try (Connection conn = postgreSQLContainer.createConnection("")) {
            try (Statement st = conn.createStatement()) {
                try (ResultSet rs = st.executeQuery("insert into job_queue (type, payload) values ('test', '{}'::jsonb) returning id")) {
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
}
