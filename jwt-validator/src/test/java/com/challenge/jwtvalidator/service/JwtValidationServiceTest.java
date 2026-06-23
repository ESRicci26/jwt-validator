package com.challenge.jwtvalidator.service;

import com.challenge.jwtvalidator.model.ValidationResult;
import com.challenge.jwtvalidator.validator.ValidationRule;
import io.micrometer.core.instrument.simple.SimpleMeterRegistry;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@DisplayName("JwtValidationService")
class JwtValidationServiceTest {

    private static final String VALID_TOKEN =
        "eyJhbGciOiJIUzI1NiJ9" +
        ".eyJSb2xlIjoiQWRtaW4iLCJTZWVkIjoiNzg0MSIsIk5hbWUiOiJUb25pbmhvIEFyYXVqbyJ9" +
        ".QY05sIjtrcJnP533kQNk8QXcaleJ1Q01jWY_ZzIZuAg";

    private ValidationRule alwaysValid;
    private ValidationRule alwaysInvalid;

    @BeforeEach
    void setUp() {
        alwaysValid = claims -> ValidationResult.valid();
        alwaysInvalid = claims -> ValidationResult.invalid("Rule failed");
    }

    @Test
    @DisplayName("all rules pass → valid result")
    void allRulesPass_returnsValid() {
        JwtValidationService service = new JwtValidationService(
            List.of(alwaysValid, alwaysValid),
            new SimpleMeterRegistry()
        );
        ValidationResult result = service.validate(VALID_TOKEN);
        assertThat(result.isValid()).isTrue();
    }

    @Test
    @DisplayName("one rule fails → invalid result with reason")
    void oneRuleFails_returnsInvalid() {
        JwtValidationService service = new JwtValidationService(
            List.of(alwaysValid, alwaysInvalid),
            new SimpleMeterRegistry()
        );
        ValidationResult result = service.validate(VALID_TOKEN);
        assertThat(result.isValid()).isFalse();
        assertThat(result.getReason()).isEqualTo("Rule failed");
    }

    @Test
    @DisplayName("malformed token → invalid result")
    void malformedToken_returnsInvalid() {
        JwtValidationService service = new JwtValidationService(
            List.of(alwaysValid),
            new SimpleMeterRegistry()
        );
        ValidationResult result = service.validate("not-a-jwt-at-all");
        assertThat(result.isValid()).isFalse();
    }

    @Test
    @DisplayName("null token → invalid result")
    void nullToken_returnsInvalid() {
        JwtValidationService service = new JwtValidationService(
            List.of(alwaysValid),
            new SimpleMeterRegistry()
        );
        ValidationResult result = service.validate(null);
        assertThat(result.isValid()).isFalse();
    }

    @Test
    @DisplayName("first rule fails → second rule is never called (short-circuit)")
    void firstRuleFails_shortCircuits() {
        ValidationRule spyRule = mock(ValidationRule.class);
        JwtValidationService service = new JwtValidationService(
            List.of(alwaysInvalid, spyRule),
            new SimpleMeterRegistry()
        );
        service.validate(VALID_TOKEN);
        verify(spyRule, never()).validate(any());
    }
}
