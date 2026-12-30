package com.hrushi.jobqueue.demo.register;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
class RegisterController {
    private final RegisterService registerService;

    RegisterController(RegisterService registerService) {
        this.registerService = registerService;
    }

    @PostMapping("/register")
    RegisterResponse register(@RequestBody RegisterRequest request) {
        registerService.register(request);
        return new RegisterResponse(true, "you will receive a greeting email");
    }
}
