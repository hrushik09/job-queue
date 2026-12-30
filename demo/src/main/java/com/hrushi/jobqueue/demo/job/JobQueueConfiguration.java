package com.hrushi.jobqueue.demo.job;

import com.hrushi.jobqueue.JobQueue;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
class JobQueueConfiguration {
    @Bean
    JobQueue jobQueue() {
        return new JobQueue();
    }
}
