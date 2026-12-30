package com.hrushi.jobqueue.demo.register;

import com.hrushi.jobqueue.JobQueue;
import com.hrushi.jobqueue.demo.greet.Greeting;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.databind.json.JsonMapper;

import java.sql.Connection;

@Service
class RegisterService {
    private final JdbcClient jdbcClient;
    private final JobQueue jobQueue;
    private final JdbcTemplate jdbcTemplate;
    private final JsonMapper jsonMapper;

    RegisterService(JdbcClient jdbcClient, JobQueue jobQueue, JdbcTemplate jdbcTemplate, JsonMapper jsonMapper) {
        this.jdbcClient = jdbcClient;
        this.jobQueue = jobQueue;
        this.jdbcTemplate = jdbcTemplate;
        this.jsonMapper = jsonMapper;
    }

    @Transactional
    void register(RegisterRequest request) {
        jdbcClient.sql("""
                        insert into users (first_name, last_name, email, address)
                        values (:firstName, :lastName, :email, :address)
                        """)
                .param("firstName", request.firstName())
                .param("lastName", request.lastName())
                .param("email", request.email())
                .param("address", request.address())
                .update();
        Greeting greeting = new Greeting(request.firstName(), request.lastName(), request.email());
        jdbcTemplate.execute((Connection conn) -> {
            jobQueue.enqueue(conn, "greet", jsonMapper.writeValueAsString(greeting));
            return null;
        });
    }
}
