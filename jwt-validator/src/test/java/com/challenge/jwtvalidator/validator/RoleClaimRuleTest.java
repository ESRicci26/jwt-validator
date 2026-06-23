package com.challenge.jwtvalidator.validator;

import com.challenge.jwtvalidator.model.ValidationResult;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.HashMap;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("RoleClaimRule")
class RoleClaimRuleTest {

    private RoleClaimRule rule;

    @BeforeEach
    void setUp() {
        rule = new RoleClaimRule();
    }

    @ParameterizedTest(name = "Role={0} → valid")
    @ValueSource(strings = {"Admin", "Member", "External"})
    void shouldReturnValid_whenRoleIsAllowed(String role) {
        ValidationResult result = rule.validate(claimsWithRole(role));
        assertThat(result.isValid()).isTrue();
    }

    @ParameterizedTest(name = "Role={0} → invalid")
    @ValueSource(strings = {"admin", "ADMIN", "User", "SuperAdmin", "", "unknown"})
    void shouldReturnInvalid_whenRoleIsNotAllowed(String role) {
        ValidationResult result = rule.validate(claimsWithRole(role));
        assertThat(result.isValid()).isFalse();
        assertThat(result.getReason()).contains("Role");
    }

    private Map<String, Object> claimsWithRole(String role) {
        Map<String, Object> claims = new HashMap<>();
        claims.put("Role", role);
        return claims;
    }
}
