package com.hrushi.jobqueue;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.assertj.core.api.Assertions.assertThatThrownBy;

class HandlerRegistrationTest {
    @Test
    void givenNullType_whenCreatingHandlerRegistration_thenThrows() {
        assertThatThrownBy(() -> new HandlerRegistration(null, _ -> {}))
                .isInstanceOf(NullPointerException.class)
                .hasMessage("type must not be null");
    }

    @Test
    void givenNullHandler_whenCreatingHandlerRegistration_thenThrows() {
        assertThatThrownBy(() -> new HandlerRegistration("test", null))
                .isInstanceOf(NullPointerException.class)
                .hasMessage("handler must not be null");
    }

    @ParameterizedTest
    @ValueSource(ints = {0, 37})
    void givenTypeLengthOutsideRange_whenCreatingHandlerRegistration_thenThrows(int length) {
        String type = "a".repeat(length);
        assertThatThrownBy(() -> new HandlerRegistration(type, _ -> {}))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("type length must be [1, 36]");
    }
}
