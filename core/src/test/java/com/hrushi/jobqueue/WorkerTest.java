package com.hrushi.jobqueue;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class WorkerTest {
    @Test
    void givenWorkerNotYetStarted_whenStart_thenPollerThreadIsPresent() {
        Worker worker = new Worker(List.of());
        worker.start();
        assertThat(Thread.getAllStackTraces().keySet())
                .extracting(Thread::getName)
                .contains("job-poller");
    }

    @Test
    void givenStartedWorker_whenStop_thenPollerThreadIsAbsent() {
        Worker worker = new Worker(List.of());
        worker.start();
        worker.stop();
        assertThat(Thread.getAllStackTraces().keySet())
                .extracting(Thread::getName)
                .doesNotContain("job-poller");
    }
}
