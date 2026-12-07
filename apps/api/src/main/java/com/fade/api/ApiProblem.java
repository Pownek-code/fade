package com.fade.api;

import java.util.List;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * Documentation only: the exact JSON shape of our error responses, for the OpenAPI contract.
 *
 * <p>At runtime errors are Spring's {@link org.springframework.http.ProblemDetail}, but its Java
 * shape (a nested {@code properties} map) is not its JSON shape (extra members like {@code
 * errors} are written at the top level). Describing it with this record gives the generated
 * TypeScript client the real fields.
 */
@Schema(name = "Problem", description = "Error response (RFC 9457 Problem Details)")
public record ApiProblem(
        @Schema(description = "Error type URI; absent means about:blank") String type,
        @Schema(example = "Invalid request", requiredMode = Schema.RequiredMode.REQUIRED) String title,
        @Schema(example = "400", requiredMode = Schema.RequiredMode.REQUIRED) int status,
        @Schema(example = "One or more fields are invalid.") String detail,
        @Schema(example = "/api/waitlist") String instance,
        @Schema(description = "Present on validation errors: which fields are wrong") List<FieldError> errors) {

    @Schema(name = "FieldError")
    public record FieldError(
            @Schema(example = "email", requiredMode = Schema.RequiredMode.REQUIRED) String field,
            @Schema(example = "must be a well-formed email address", requiredMode = Schema.RequiredMode.REQUIRED)
            String message) {
    }
}
