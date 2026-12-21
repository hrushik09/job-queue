package com.hrushi.jobqueue.demo;

import org.springframework.boot.SpringApplication;

class TestDemoApplication {
    static void main(String[] args) {
        SpringApplication.from(DemoApplication::main)
                .with(TestcontainersConfiguration.class)
                .run(args);
    }
}
