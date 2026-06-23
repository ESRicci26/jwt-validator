package com.challenge.jwtvalidator.validator;

import com.challenge.jwtvalidator.model.ValidationResult;
import org.springframework.stereotype.Component;

import java.util.Map;

/**
 * Valida se o JWT contém exatamente três claims: Name, Role e Seed.
 */
@Component
public class ClaimCountRule implements ValidationRule {

    private static final int REQUIRED_CLAIM_COUNT = 3;

    @Override
    public ValidationResult validate(Map<String, Object> claims) {
        if (claims.size() != REQUIRED_CLAIM_COUNT) {
            return ValidationResult.invalid(
                String.format("O JWT deve conter exatamente %d claims (Name, Role, Seed), mas descobriu %d",
                    REQUIRED_CLAIM_COUNT, claims.size())
            );
        }
        return ValidationResult.valid();
    }
}
