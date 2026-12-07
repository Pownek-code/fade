package com.fade.api.waitlist;

import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.fade.api.ApiProblem;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * HTTP only: read the JSON, validate it, call the service, choose the status code. No rules
 * here.
 *
 * <p>The {@code io.swagger.v3.oas.annotations} annotations don't change behaviour: springdoc
 * reads them to describe the endpoints in the OpenAPI contract (openapi.json).
 */
@RestController
// produces: every endpoint here answers JSON (the contract says application/json, not */*).
@RequestMapping(path = "/api/waitlist", produces = MediaType.APPLICATION_JSON_VALUE)
@Tag(name = "Waitlist", description = "Join the waitlist and see how many people are waiting.")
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
    @Operation(
            operationId = "joinWaitlist",
            summary = "Join the waitlist",
            description = "Adds the email (trimmed and lower-cased) and returns its position. "
                    + "Joining again with the same email changes nothing and returns the same position.")
    @ApiResponse(responseCode = "201", description = "New email added to the waitlist")
    @ApiResponse(responseCode = "200", description = "Email already on the waitlist (nothing added)")
    @ApiResponse(
            responseCode = "400",
            description = "Invalid, missing or malformed email",
            content = @Content(
                    mediaType = "application/problem+json",
                    schema = @Schema(implementation = ApiProblem.class)))
    ResponseEntity<PositionResponse> join(@Valid @RequestBody JoinRequest request) {
        WaitlistService.JoinResult result = service.join(request.email());
        // 201 Created: a new row exists. 200 OK: nothing new, same answer as the first time.
        HttpStatus status = result.created() ? HttpStatus.CREATED : HttpStatus.OK;
        return ResponseEntity.status(status).body(new PositionResponse(result.position()));
    }

    @GetMapping("/count")
    @Operation(operationId = "countWaitlist", summary = "How many people are waiting")
    @ApiResponse(responseCode = "200", description = "The number of emails on the waitlist")
    CountResponse count() {
        return new CountResponse(service.count());
    }

    /**
     * The request body. The compact constructor normalizes the email as soon as Jackson builds
     * the record, so validation checks the cleaned value ({@code " A@B.com "} is valid).
     */
    @Schema(description = "Who wants to join")
    record JoinRequest(
            @Schema(description = "Email address; trimmed and lower-cased by the server", example = "you@example.com")
            @NotBlank @Email @Size(max = 254)
            String email) {
        JoinRequest {
            email = WaitlistService.normalize(email);
        }
    }

    @Schema(description = "Where this email is on the waitlist")
    record PositionResponse(
            @Schema(description = "1 = first person who joined", example = "42", requiredMode = Schema.RequiredMode.REQUIRED)
            long position) {
    }

    @Schema(description = "Size of the waitlist")
    record CountResponse(
            @Schema(description = "Number of emails on the waitlist", example = "1204", requiredMode = Schema.RequiredMode.REQUIRED)
            long count) {
    }
}
