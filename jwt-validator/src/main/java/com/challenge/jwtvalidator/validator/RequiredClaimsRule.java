package com.challenge.jwtvalidator.validator;

import com.challenge.jwtvalidator.model.ValidationResult;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.Set;

/**
 * Valida se o JWT contém todas as chaves de *claim* obrigatórias: Name, Role e Seed.
 */
@Component
public class RequiredClaimsRule implements ValidationRule {

    static final Set<String> REQUIRED_CLAIMS = Set.of("Name", "Role", "Seed");

    @Override
    public ValidationResult validate(Map<String, Object> claims) {
        for (String required : REQUIRED_CLAIMS) {
            if (!claims.containsKey(required)) {
                return ValidationResult.invalid(
                    String.format("Campo obrigatório ausente claim: '%s'", required)
                );
            }
        }
        return ValidationResult.valid();
    }
}
