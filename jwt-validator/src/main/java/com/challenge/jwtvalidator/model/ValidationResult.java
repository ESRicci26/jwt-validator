package com.challenge.jwtvalidator.model;

import com.fasterxml.jackson.annotation.JsonInclude;
import io.swagger.v3.oas.annotations.media.Schema;

@JsonInclude(JsonInclude.Include.NON_NULL)
@Schema(description = "Resultado da validação do JWT")
public class ValidationResult {

    @Schema(description = "Se o JWT é válido", example = "true")
    private final boolean valid;

    @Schema(description = "Motivo da invalidez (presente apenas quando inválido)", example = "Claim 'Name' contém caracteres numéricos")
    private final String reason;

    private ValidationResult(boolean valid, String reason) {
        this.valid = valid;
        this.reason = reason;
    }

    public static ValidationResult valid() {
        return new ValidationResult(true, null);
    }

    public static ValidationResult invalid(String reason) {
        return new ValidationResult(false, reason);
    }

    public boolean isValid() {
        return valid;
    }

    public String getReason() {
        return reason;
    }
}
