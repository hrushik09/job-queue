package com.hrushi.jobqueue.demo.job;

import com.hrushi.jobqueue.Jobs;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
class JobsConfiguration {
    @Bean
    Jobs jobs() {
        return new Jobs();
    }
}
