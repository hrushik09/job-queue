package com.hrushi.jobqueue.demo.register;

import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
class RegisterService {
    private final JdbcClient jdbcClient;

    RegisterService(JdbcClient jdbcClient) {
        this.jdbcClient = jdbcClient;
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
    }
}
