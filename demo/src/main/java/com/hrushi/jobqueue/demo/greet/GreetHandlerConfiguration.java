package com.hrushi.jobqueue.demo.greet;

import com.hrushi.jobqueue.Handler;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import tools.jackson.databind.json.JsonMapper;

import java.util.concurrent.ThreadLocalRandom;

@Configuration
class GreetHandlerConfiguration {
    private static final Logger log = LoggerFactory.getLogger(GreetHandlerConfiguration.class);

    @Bean
    Handler greetHandler(JsonMapper jsonMapper) {
        return s -> {
            Greeting greeting = jsonMapper.readValue(s, Greeting.class);
            log.info("(dummy) sending greeting email to {}", greeting.email());
            try {
                Thread.sleep(ThreadLocalRandom.current().nextLong(100, 801));
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                throw new RuntimeException(e);
            }
            log.info("(dummy) sent greeting email to {}", greeting.email());
        };
    }
}
