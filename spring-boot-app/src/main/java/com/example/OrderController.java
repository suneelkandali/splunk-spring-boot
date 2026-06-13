package com.example;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1")
public class OrderController {

    private static final Logger logger = LoggerFactory.getLogger(OrderController.class);

    @GetMapping("/orders")
    public String createOrder() {
        // Structured logging makes Splunk indexing incredibly powerful
        logger.info("ACTION=CREATE_ORDER STATUS=INITIATED customerId=12345");
        
        try {
            // Your API logic here
            logger.info("ACTION=CREATE_ORDER STATUS=SUCCESS orderId=99887");
            return "Order Created Successfully";
        } catch (Exception e) {
            logger.error("ACTION=CREATE_ORDER STATUS=FAILED error=\"{}\"", e.getMessage());
            throw e;
        }
    }
}