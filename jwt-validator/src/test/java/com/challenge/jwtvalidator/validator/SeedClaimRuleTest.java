package com.challenge.jwtvalidator.validator;

import com.challenge.jwtvalidator.model.ValidationResult;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.HashMap;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("SeedClaimRule")
class SeedClaimRuleTest {

    private SeedClaimRule rule;

    @BeforeEach
    void setUp() {
        rule = new SeedClaimRule();
    }

    @ParameterizedTest(name = "{0} is prime → valid")
    @ValueSource(longs = {2, 3, 5, 7, 11, 7841, 88037, 14627})
    void shouldReturnValid_whenSeedIsPrime(long prime) {
        ValidationResult result = rule.validate(claimsWithSeed(String.valueOf(prime)));
        assertThat(result.isValid()).isTrue();
    }

    @ParameterizedTest(name = "{0} is not prime → invalid")
    @ValueSource(longs = {0, 1, 4, 6, 8, 9, 10, 12, 72341})
    void shouldReturnInvalid_whenSeedIsNotPrime(long notPrime) {
        ValidationResult result = rule.validate(claimsWithSeed(String.valueOf(notPrime)));
        assertThat(result.isValid()).isFalse();
        assertThat(result.getReason()).contains("prime");
    }

    @Test
    @DisplayName("non-numeric seed → invalid")
    void shouldReturnInvalid_whenSeedIsNotNumeric() {
        ValidationResult result = rule.validate(claimsWithSeed("abc"));
        assertThat(result.isValid()).isFalse();
        assertThat(result.getReason()).contains("numeric");
    }

    @Test
    @DisplayName("missing seed claim → valid (deferred to RequiredClaimsRule)")
    void shouldReturnValid_whenSeedClaimAbsent() {
        ValidationResult result = rule.validate(Map.of());
        assertThat(result.isValid()).isTrue();
    }

    @Test
    @DisplayName("isPrime: 2 is prime")
    void isPrime_two() {
        assertThat(rule.isPrime(2)).isTrue();
    }

    @Test
    @DisplayName("isPrime: negative number is not prime")
    void isPrime_negative() {
        assertThat(rule.isPrime(-5)).isFalse();
    }

    private Map<String, Object> claimsWithSeed(String seed) {
        Map<String, Object> claims = new HashMap<>();
        claims.put("Seed", seed);
        return claims;
    }
}
