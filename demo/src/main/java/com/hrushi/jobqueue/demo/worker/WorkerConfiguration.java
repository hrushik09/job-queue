package com.hrushi.jobqueue.demo.worker;

import com.hrushi.jobqueue.Handler;
import com.hrushi.jobqueue.HandlerRegistration;
import com.hrushi.jobqueue.Worker;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import javax.sql.DataSource;
import java.util.List;

@Configuration
class WorkerConfiguration {
    @Bean(initMethod = "start", destroyMethod = "stop")
    Worker worker(Handler greetHandler, DataSource dataSource) {
        List<HandlerRegistration> registrations = List.of(new HandlerRegistration("greet", greetHandler));
        return new Worker(registrations, dataSource);
    }
}
