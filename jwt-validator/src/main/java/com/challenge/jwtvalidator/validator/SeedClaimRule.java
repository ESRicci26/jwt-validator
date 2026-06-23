package com.challenge.jwtvalidator.validator;

import com.challenge.jwtvalidator.model.ValidationResult;
import org.springframework.stereotype.Component;

import java.util.Map;

/** 
* Valida a reivindicação Seed: 
* - Deve ser uma string numérica representando um número primo 
*/
@Component
public class SeedClaimRule implements ValidationRule {

    @Override
    public ValidationResult validate(Map<String, Object> claims) {
        Object seedObj = claims.get("Seed");
        if (seedObj == null) {
            return ValidationResult.valid(); // tratado pela RequiredClaimsRule
        }

        String seedStr = seedObj.toString();

        long seed;
        try {
            seed = Long.parseLong(seedStr);
        } catch (NumberFormatException e) {
            return ValidationResult.invalid(
                String.format("Claim 'Seed' deve ser um valor numérico, mas era '%s'", seedStr)
            );
        }

        if (!isPrime(seed)) {
            return ValidationResult.invalid(
                String.format("Claim 'Seed' deve ser um número primo, mas %d não é primo", seed)
            );
        }

        return ValidationResult.valid();
    }

    /**
    * Teste de primalidade eficiente utilizando divisão por tentativa até sqrt(n). 
    * Trata casos de borda para números <= 1 e números pares. 
    *
    * @param n o número a ser testado
    * @return true se n for primo
    */    
    boolean isPrime(long n) {
        if (n < 2) return false;
        if (n == 2) return true;
        if (n % 2 == 0) return false;

        for (long i = 3; i * i <= n; i += 2) {
            if (n % i == 0) return false;
        }
        return true;
    }
}
