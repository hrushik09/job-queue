package com.hrushi.jobqueue;

import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;

import static org.assertj.core.api.Assertions.assertThat;

class SchemaLocationTest {
    @Test
    void givenSchemaLocation_whenRead_thenNotEmpty() throws IOException {
        try (InputStream in = getClass().getResourceAsStream("/schema.sql")) {
            assertThat(in).isNotNull();
            String sql = new String(in.readAllBytes(), StandardCharsets.UTF_8);
            assertThat(sql).isNotEmpty();
        }
    }
}
