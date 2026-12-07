package com.fade.api.ping;

import java.time.Instant;

import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;

@RestController
@RequestMapping(path = "/api", produces = MediaType.APPLICATION_JSON_VALUE)
@Tag(name = "Ping", description = "Check the API answers.")
public class PingController {

    public record PingResponse(String message, Instant time) {
    }

    @GetMapping("/ping")
    @Operation(operationId = "ping", summary = "Answers pong with the server time")
    public PingResponse ping() {
        return new PingResponse("pong", Instant.now());
    }
}
