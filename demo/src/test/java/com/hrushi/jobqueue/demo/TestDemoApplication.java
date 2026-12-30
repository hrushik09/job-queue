package com.hrushi.jobqueue.demo;

import org.springframework.boot.SpringApplication;

class TestDemoApplication {
    public static void main(String[] args) {
        SpringApplication.from(DemoApplication::main)
                .with(TestcontainersConfiguration.class)
                .run(args);
    }
}
