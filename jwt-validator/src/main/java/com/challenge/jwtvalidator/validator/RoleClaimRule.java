package com.challenge.jwtvalidator.validator;

import com.challenge.jwtvalidator.model.ValidationResult;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.Set;

/**
* Valida a claim de função (Role):
* - Deve ser exatamente um dos seguintes valores: Admin, Member, External
*/
@Component
public class RoleClaimRule implements ValidationRule {

    static final Set<String> VALID_ROLES = Set.of("Admin", "Member", "External");

    @Override
    public ValidationResult validate(Map<String, Object> claims) {
        Object roleObj = claims.get("Role");
        if (roleObj == null) {
            return ValidationResult.valid(); // tratado pela RequiredClaimsRule
        }

        String role = roleObj.toString();

        if (!VALID_ROLES.contains(role)) {
            return ValidationResult.invalid(
                String.format("Claim 'Role' deve ser um dos %s, mas foi '%s'", VALID_ROLES, role)
            );
        }

        return ValidationResult.valid();
    }
}
