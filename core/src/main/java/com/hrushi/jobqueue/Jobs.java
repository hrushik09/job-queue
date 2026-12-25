package com.hrushi.jobqueue;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class Jobs {
    public long enqueue(Connection connection, String jobType, String jobPayload) throws SQLException {
        if (jobType.isEmpty() || jobType.length() > 36) {
            throw new IllegalArgumentException("jobType length must be [1, 36]");
        }
        if (connection.getAutoCommit()) {
            throw new AutoCommitConnectionRejectedException();
        }
        try (PreparedStatement ps = connection.prepareStatement("""
                insert into job_queue (job_type, job_payload)
                values (?, ?::jsonb)
                returning id
                """)) {
            ps.setString(1, jobType);
            ps.setString(2, jobPayload);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    throw new IllegalStateException("expected one row, got none");
                }
                return rs.getLong("id");
            }
        }
    }
}
