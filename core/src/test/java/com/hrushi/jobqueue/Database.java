package com.hrushi.jobqueue;

import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.postgresql.PostgreSQLContainer;

@Testcontainers
abstract class Database {
    @Container
    protected PostgreSQLContainer postgreSQLContainer = new PostgreSQLContainer("postgres:18");
}
