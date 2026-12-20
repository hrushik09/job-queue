package com.hrushi.jobqueue;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Map;

public class Jobs {
    private final Registry registry;

    public Jobs(Map<String, Handler> handlers) {
        this.registry = new Registry(handlers);
    }

    public long enqueue(DataSource dataSource, String jobType, String jobPayload) {
        try (Connection conn = dataSource.getConnection()) {
            try (PreparedStatement ps = conn.prepareStatement("""
                    insert into job_queue (job_type, status, job_payload)
                    values (?, 'PENDING', ?::jsonb)
                    returning id
                    """)) {
                ps.setString(1, jobType);
                ps.setString(2, jobPayload);
                try (ResultSet rs = ps.executeQuery()) {
                    rs.next();
                    return rs.getLong("id");
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }
}
