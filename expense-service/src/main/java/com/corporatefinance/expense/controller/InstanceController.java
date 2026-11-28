package com.corporatefinance.expense.controller;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/** Shows which running instance handled the request - handy to demonstrate load balancing. */
@RestController
@RequestMapping("/api/expenses")
public class InstanceController {

    private final String application;
    private final String port;

    public InstanceController(@Value("${spring.application.name}") String application,
                              @Value("${server.port}") String port) {
        this.application = application;
        this.port = port;
    }

    @GetMapping("/instance-info")
    public Map<String, String> info() {
        return Map.of("service", application, "port", port);
    }
}
