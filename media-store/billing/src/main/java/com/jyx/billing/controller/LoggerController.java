package com.jyx.billing.controller;

import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@Slf4j
@RestController
public class LoggerController {

    @GetMapping("/log")
    public String generateLogs() {
        log.trace("This is a TRACE message from controller.");
        log.debug("This is a DEBUG message from controller.");
        log.info("This is an INFO message from controller.");
        log.warn("This is a WARN message from controller.");
        log.error("This is an ERROR message from controller.");
        return "Logs generated!";
    }
}
