package com.hrushi.jobqueue;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class RegistryTest {
    @Test
    void givenHandlerRegistrations_whenRegistryIsCreated_thenHandlerCanBeFetchedForType() {
        Handler emptyHandler = _ -> {};
        Handler logHandler = _ -> {};
        Handler throwHandler = _ -> {};
        Registry registry = new Registry(List.of(
                new HandlerRegistration("empty", emptyHandler),
                new HandlerRegistration("log", logHandler),
                new HandlerRegistration("throw", throwHandler)));
        assertThat(registry.handlerFor("empty")).isSameAs(emptyHandler);
        assertThat(registry.handlerFor("log")).isSameAs(logHandler);
        assertThat(registry.handlerFor("throw")).isSameAs(throwHandler);
    }

    @Test
    void givenDuplicateTypes_whenCreatingRegistry_thenThrows() {
        Handler emptyHandler = _ -> {};
        Handler logHandler = _ -> {};
        assertThatThrownBy(() -> new Registry(List.of(
                new HandlerRegistration("empty", emptyHandler),
                new HandlerRegistration("empty", logHandler))))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("type 'empty' is present more than once");
    }

    @Test
    void givenNullType_whenHandlerForIsCalled_thenThrows() {
        Registry registry = new Registry(List.of());
        assertThatThrownBy(() -> registry.handlerFor(null))
                .isInstanceOf(NullPointerException.class)
                .hasMessage("type must not be null");
    }

    @Test
    void givenNoHandlerForType_whenHandlerForIsCalled_thenThrows() {
        Registry registry = new Registry(List.of());
        assertThatThrownBy(() -> registry.handlerFor("missing"))
                .isInstanceOf(HandlerNotFoundException.class)
                .hasMessage("no handler found for type 'missing'");
    }
}
