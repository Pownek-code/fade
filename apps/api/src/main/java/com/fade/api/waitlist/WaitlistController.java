package com.fade.api.waitlist;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * HTTP only: read the JSON, validate it, call the service, choose the status code. No rules
 * here.
 */
@RestController
@RequestMapping("/api/waitlist")
class WaitlistController {

    private final WaitlistService service;

    WaitlistController(WaitlistService service) {
        this.service = service;
    }

    /**
     * {@code @Valid} runs the constraints on the request record before this method is called. If
     * one fails, Spring throws MethodArgumentNotValidException and the method never runs; {@link
     * com.fade.api.ApiExceptionHandler} turns that into a 400 Problem Details response.
     */
    @PostMapping
    ResponseEntity<PositionResponse> join(@Valid @RequestBody JoinRequest request) {
        WaitlistService.JoinResult result = service.join(request.email());
        // 201 Created: a new row exists. 200 OK: nothing new, same answer as the first time.
        HttpStatus status = result.created() ? HttpStatus.CREATED : HttpStatus.OK;
        return ResponseEntity.status(status).body(new PositionResponse(result.position()));
    }

    @GetMapping("/count")
    CountResponse count() {
        return new CountResponse(service.count());
    }

    /**
     * The request body. The compact constructor normalizes the email as soon as Jackson builds
     * the record, so validation checks the cleaned value ({@code " A@B.com "} is valid).
     */
    record JoinRequest(@NotBlank @Email @Size(max = 254) String email) {
        JoinRequest {
            email = WaitlistService.normalize(email);
        }
    }

    record PositionResponse(long position) {
    }

    record CountResponse(long count) {
    }
}
