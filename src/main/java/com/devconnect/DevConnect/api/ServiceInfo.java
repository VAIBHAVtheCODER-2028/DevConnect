package com.devconnect.DevConnect.api;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
class ServiceInfo {
    record Status(String service, String status, String version) {}

    private final Status details;

    ServiceInfo(@Value("${spring.application.name}") String application) {
        details = new Status(application, "UP", "v1");
    }

    @GetMapping(value = "/health", produces = "text/plain")
    String ping() {
        return "OK";
    }

    @GetMapping("/api/v1/status")
    Status describe() {
        return details;
    }
}
