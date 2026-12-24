package com.hrushi.jobqueue;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.assertj.core.api.Assertions.assertThatThrownBy;

class HandlerRegistrationTest {
    @Test
    void givenNullJobType_whenCreatingHandlerRegistration_thenThrows() {
        assertThatThrownBy(() -> new HandlerRegistration(null, _ -> {}))
                .isInstanceOf(NullPointerException.class)
                .hasMessage("jobType must not be null");
    }

    @Test
    void givenNullHandler_whenCreatingHandlerRegistration_thenThrows() {
        assertThatThrownBy(() -> new HandlerRegistration("test", null))
                .isInstanceOf(NullPointerException.class)
                .hasMessage("handler must not be null");
    }

    @ParameterizedTest
    @ValueSource(ints = {0, 37})
    void givenJobTypeLengthOutsideRange_whenCreatingHandlerRegistration_thenThrows(int length) {
        String jobType = "a".repeat(length);
        assertThatThrownBy(() -> new HandlerRegistration(jobType, _ -> {}))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("jobType length must be [1, 36]");
    }
}
