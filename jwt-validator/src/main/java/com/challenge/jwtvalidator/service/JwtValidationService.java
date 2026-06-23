package com.challenge.jwtvalidator.service;

import com.challenge.jwtvalidator.model.ValidationResult;
import com.challenge.jwtvalidator.validator.ValidationRule;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.MeterRegistry;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

/** 
* Serviço principal responsável pela validação do JWT. 
* 
* <p>Analisa o JWT bruto (sem verificação de assinatura, pois nenhum segredo é fornecido), 
* então delega para uma cadeia ordenada de implementações de {@link ValidationRule}. 
* As regras são aplicadas por ordem de declaração; a primeira falha provoca um curto-circuito na cadeia. 
* 
* <p>Decisões de projeto: 
* <ul> 
* <li>Sem verificação de segredo/chave: o desafio não fornece uma chave de assinatura, 
* portanto, apenas a validação estrutural e em nível de declaração é realizada.</li> 
* <li>As regras são injetadas como uma lista, permitindo fácil adição de novas regras 
* sem modificar esta classe (Princípio Aberto/Fechado).</li> 
* </ul> 
*/
@Service
public class JwtValidationService {

    private static final Logger log = LoggerFactory.getLogger(JwtValidationService.class);

    private final List<ValidationRule> rules;
    private final Counter validCounter;
    private final Counter invalidCounter;

    public JwtValidationService(List<ValidationRule> rules, MeterRegistry meterRegistry) {
        this.rules = rules;
        this.validCounter   = meterRegistry.counter("jwt.validation", "result", "valid");
        this.invalidCounter = meterRegistry.counter("jwt.validation", "result", "invalid");
    }

    /**
    * Valida a string JWT fornecida com base em todas as regras configuradas. 
    *
    * @param token a string JWT bruta
    * @return {@link ValidationResult} indicando a validade e, opcionalmente, o motivo da falha
    */
    public ValidationResult validate(String token) {
        log.info("Iniciando a validação do JWT");

        Map<String, Object> claims;
        try {
            claims = parseUnsignedClaims(token);
        } catch (JwtException | IllegalArgumentException e) {
            log.warn("Falha na análise estrutural do JWT: {}", e.getMessage());
            invalidCounter.increment();
            return ValidationResult.invalid("Estrutura de JWT inválida: " + e.getMessage());
        }

        log.debug("JWT analisado com sucesso. Claims count: {}", claims.size());

        for (ValidationRule rule : rules) {
            ValidationResult result = rule.validate(claims);
            if (!result.isValid()) {
                log.warn("A validação falhou [rule={}]: {}", rule.getClass().getSimpleName(), result.getReason());
                invalidCounter.increment();
                return result;
            }
        }

        log.info("Validação do JWT bem-sucedida");
        validCounter.increment();
        return ValidationResult.valid();
    }

    /**
    * Analisa as claims de um JWT sem verificar a assinatura. 
    *
    * <p>O JJWT exige uma solução alternativa para a análise sem assinatura:
    * dividir o token, remover a assinatura e analisar a forma compacta não assinada. 
    */    
    private Map<String, Object> parseUnsignedClaims(String token) {
        if (token == null || token.isBlank()) {
            throw new IllegalArgumentException("O Token não deve ser nulo ou vazio.");
        }

        String[] parts = token.split("\\.");
        if (parts.length != 3) {
            throw new JwtException("O JWT deve ter exatamente 3 partes separadas por '.'");
        }

        // Remova a parte da assinatura para realizar a análise sem verificação de chave.
        String unsignedToken = parts[0] + "." + parts[1] + ".";

        Claims claims = Jwts.parserBuilder()
                .build()
                .parseClaimsJwt(unsignedToken)
                .getBody();

        return claims;
    }
}
