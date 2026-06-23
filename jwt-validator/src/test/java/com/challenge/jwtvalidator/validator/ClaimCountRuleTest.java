package com.challenge.jwtvalidator.validator;

import com.challenge.jwtvalidator.model.ValidationResult;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("ClaimCountRule")
class ClaimCountRuleTest {

    private ClaimCountRule rule;

    @BeforeEach
    void setUp() {
        rule = new ClaimCountRule();
    }

    @Test
    @DisplayName("exactly 3 claims → valid")
    void shouldReturnValid_whenExactly3Claims() {
        Map<String, Object> claims = Map.of("Name", "Alice", "Role", "Admin", "Seed", "7");
        assertThat(rule.validate(claims).isValid()).isTrue();
    }

    @Test
    @DisplayName("2 claims → invalid")
    void shouldReturnInvalid_whenFewerThan3Claims() {
        Map<String, Object> claims = Map.of("Name", "Alice", "Role", "Admin");
        ValidationResult result = rule.validate(claims);
        assertThat(result.isValid()).isFalse();
        assertThat(result.getReason()).contains("3");
    }

    @Test
    @DisplayName("4 claims (extra Org) → invalid")
    void shouldReturnInvalid_whenMoreThan3Claims() {
        Map<String, Object> claims = Map.of("Name", "Alice", "Role", "Admin", "Seed", "7", "Org", "BR");
        ValidationResult result = rule.validate(claims);
        assertThat(result.isValid()).isFalse();
        assertThat(result.getReason()).contains("4");
    }
}
