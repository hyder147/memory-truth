package com.memorytruth;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@SpringBootApplication
@RestController
public class MemoryTruthApplication {
    public static void main(String[] args) {
        SpringApplication.run(MemoryTruthApplication.class, args);
    }

    @GetMapping("/api/health")
    public String health() {
        return "Memory Truth backend is alive";
    }
}
