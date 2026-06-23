package com.challenge.jwtvalidator.validator;

import com.challenge.jwtvalidator.model.ValidationResult;
import org.springframework.stereotype.Component;

import java.util.Map;

/**
* Valida a claim de nome:
* - Não deve conter caracteres numéricos
* - Não deve exceder 256 caracteres
*/
@Component
public class NameClaimRule implements ValidationRule {

    private static final int MAX_NAME_LENGTH = 256;

    @Override
    public ValidationResult validate(Map<String, Object> claims) {
        Object nameObj = claims.get("Name");
        if (nameObj == null) {
            return ValidationResult.valid(); // tratado pela RequiredClaimsRule
        }

        String name = nameObj.toString();

        if (name.length() > MAX_NAME_LENGTH) {
            return ValidationResult.invalid(
                String.format("Claim 'Name' excede o comprimento máximo de %d caracteres", MAX_NAME_LENGTH)
            );
        }

        if (containsDigit(name)) {
            return ValidationResult.invalid(
                "Claim 'Name' não deve conter caracteres numéricos"
            );
        }

        return ValidationResult.valid();
    }

    private boolean containsDigit(String value) {
        for (char c : value.toCharArray()) {
            if (Character.isDigit(c)) {
                return true;
            }
        }
        return false;
    }
}
