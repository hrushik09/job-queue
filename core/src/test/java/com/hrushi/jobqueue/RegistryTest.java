package com.hrushi.jobqueue;

import org.junit.jupiter.api.Test;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class RegistryTest {
    private static final Logger log = LoggerFactory.getLogger(RegistryTest.class);

    @Test
    void givenHandlerRegistrations_whenRegistryIsCreated_thenHandlerCanBeFetchedForJobType() {
        Handler emptyHandler = _ -> {};
        Handler logHandler = s -> log.info("test {}", s);
        Handler throwHandler = s -> {
            throw new RuntimeException("dummy throw: " + s);
        };
        Registry registry = new Registry(List.of(
                new HandlerRegistration("empty", emptyHandler),
                new HandlerRegistration("log", logHandler),
                new HandlerRegistration("throw", throwHandler)));
        assertThat(registry.handlerFor("empty")).isEqualTo(emptyHandler);
        assertThat(registry.handlerFor("log")).isEqualTo(logHandler);
        assertThat(registry.handlerFor("throw")).isEqualTo(throwHandler);
    }

    @Test
    void givenDuplicateJobTypes_whenCreatingRegistry_thenThrows() {
        Handler emptyHandler = _ -> {};
        Handler logHandler = s -> log.info("dummy {}", s);
        assertThatThrownBy(() -> new Registry(List.of(
                new HandlerRegistration("empty", emptyHandler),
                new HandlerRegistration("empty", logHandler))))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("jobType 'empty' is present more than once");
    }

    @Test
    void givenNullJobType_whenHandlerForIsCalled_thenThrows() {
        Registry registry = new Registry(List.of());
        assertThatThrownBy(() -> registry.handlerFor(null))
                .isInstanceOf(NullPointerException.class)
                .hasMessage("jobType must not be null");
    }

    @Test
    void givenNoHandlerForJobType_whenHandlerForIsCalled_thenThrows() {
        Registry registry = new Registry(List.of());
        assertThatThrownBy(() -> registry.handlerFor("missing"))
                .isInstanceOf(HandlerNotFoundException.class)
                .hasMessage("no handler found for jobType 'missing'");
    }
}
