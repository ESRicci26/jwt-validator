package com.challenge.jwtvalidator.validator;

import com.challenge.jwtvalidator.model.ValidationResult;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("NameClaimRule")
class NameClaimRuleTest {

    private NameClaimRule rule;

    @BeforeEach
    void setUp() {
        rule = new NameClaimRule();
    }

    @Test
    @DisplayName("valid name without digits → valid")
    void shouldReturnValid_whenNameHasNoDigits() {
        ValidationResult result = rule.validate(claimsWithName("Toninho Araujo"));
        assertThat(result.isValid()).isTrue();
    }

    @Test
    @DisplayName("name with digit → invalid")
    void shouldReturnInvalid_whenNameContainsDigit() {
        ValidationResult result = rule.validate(claimsWithName("M4ria Olivia"));
        assertThat(result.isValid()).isFalse();
        assertThat(result.getReason()).contains("numeric");
    }

    @Test
    @DisplayName("name with digit at end → invalid")
    void shouldReturnInvalid_whenNameEndsWithDigit() {
        ValidationResult result = rule.validate(claimsWithName("Maria1"));
        assertThat(result.isValid()).isFalse();
    }

    @Test
    @DisplayName("name exactly 256 chars → valid")
    void shouldReturnValid_whenNameIs256Chars() {
        String name = "A".repeat(256);
        ValidationResult result = rule.validate(claimsWithName(name));
        assertThat(result.isValid()).isTrue();
    }

    @Test
    @DisplayName("name 257 chars → invalid")
    void shouldReturnInvalid_whenNameExceeds256Chars() {
        String name = "A".repeat(257);
        ValidationResult result = rule.validate(claimsWithName(name));
        assertThat(result.isValid()).isFalse();
        assertThat(result.getReason()).contains("256");
    }

    @Test
    @DisplayName("missing name claim → valid (deferred to RequiredClaimsRule)")
    void shouldReturnValid_whenNameClaimAbsent() {
        ValidationResult result = rule.validate(Map.of());
        assertThat(result.isValid()).isTrue();
    }

    private Map<String, Object> claimsWithName(String name) {
        Map<String, Object> claims = new HashMap<>();
        claims.put("Name", name);
        return claims;
    }
}
