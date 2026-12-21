package com.hrushi.jobqueue.demo;

import com.hrushi.jobqueue.Handler;
import com.hrushi.jobqueue.Worker;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import javax.sql.DataSource;
import java.util.Map;

@Configuration
class JobBeanConfiguration {
    private static final Logger log = LoggerFactory.getLogger(JobBeanConfiguration.class);
    private final DataSource dataSource;

    JobBeanConfiguration(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    @Bean(initMethod = "start", destroyMethod = "stop")
    Worker worker() {
        Handler helloHandler = s -> log.info("hello, {}", s);
        Handler byeHandler = s -> log.info("bye, {}", s);
        return new Worker(Map.of("hello", helloHandler, "bye", byeHandler), dataSource);
    }
}
