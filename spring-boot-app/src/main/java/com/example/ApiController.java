package com.example;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import java.util.Map;
import java.util.HashMap;

@RestController
public class ApiController {
    private static final Logger logger = LoggerFactory.getLogger(ApiController.class);
    @GetMapping("/api/test")
    public Map<String, String> test() {
        logger.info("ACTION=API_TEST STATUS=INITIATED customerId=12345");
        Map<String, String> response = new HashMap<>();
        response.put("status", "ok");
        response.put("message", "Splunk Spring Boot app is running latest");
        logger.info("ACTION=API_TEST STATUS=SUCCESS customerId=12345");
        return response;
    }
}
