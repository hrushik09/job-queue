package com.hrushi.jobqueue.demo;

import com.hrushi.jobqueue.Handler;
import com.hrushi.jobqueue.Jobs;
import com.hrushi.jobqueue.Worker;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import javax.sql.DataSource;
import java.util.Map;

@Component
class Runner implements CommandLineRunner {
    private static final Logger log = LoggerFactory.getLogger(Runner.class);
    private final DataSource dataSource;

    Runner(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    @Override
    public void run(String... args) throws Exception {
        Handler helloHandler = s -> log.info("hello, {}", s);
        Handler byeHandler = s -> log.info("bye, {}", s);
        Worker worker = new Worker(Map.of("hello", helloHandler, "bye", byeHandler), dataSource);
        worker.start();
        Jobs jobs = new Jobs();
        long helloId = jobs.enqueue(dataSource, "hello", """
                {"name": "John Doe"}
                """);
        log.info("enqueued hello job with id {}", helloId);
        long byeId = jobs.enqueue(dataSource, "bye", """
                {"name": "John Doe"}
                """);
        log.info("enqueued bye job with id {}", byeId);
        worker.stop();
    }
}
