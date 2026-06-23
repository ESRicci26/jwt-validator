package com.challenge.jwtvalidator.controller;

import com.challenge.jwtvalidator.model.ValidationResult;
import com.challenge.jwtvalidator.service.JwtValidationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
* Controlador REST que expõe o endpoint de validação de JWT. 
*
* <p>Decisões de design:
* <ul>
*   <li>GET com parâmetro de consulta (query parameter): o JWT é um dado somente leitura; GET é semanticamente correto. 
*       POST também seria aceitável se o token fosse tratado como o corpo de um recurso.</li>
*   <li>Retorna HTTP 200 tanto para JWTs válidos quanto inválidos: a validação em si foi bem-sucedida; 
*       o campo {@code valid} no corpo da resposta contém o resultado booleano.</li>
*   <li>Retorna HTTP 400 apenas se o parâmetro {@code token} estiver totalmente ausente.</li>
* </ul>
*/
@RestController
@RequestMapping("/api/v1/jwt")
@Tag(name = "JWT Validação", description = "Valida tokens JWT de acordo com as regras de negócio.")
public class JwtValidationController {

    private static final Logger log = LoggerFactory.getLogger(JwtValidationController.class);

    private final JwtValidationService validationService;

    public JwtValidationController(JwtValidationService validationService) {
        this.validationService = validationService;
    }

    /**
    * Valida uma string JWT. 
    *
    * @param token a string JWT a ser validada
    * @return 200 OK com um corpo {@link ValidationResult}; 400 se o parâmetro token estiver ausente
    */    
    @GetMapping("/validate")
    @Operation(
        summary = "Validar um token JWT",
        description = "Valida um JWT com base em regras estruturais e regras de negócio em nível de claim.: " +
                      "exatamente 3 declarações (Name, Role, Seed), Name sem dígitos (máx. 256 caracteres), " +
                      "Role um dos Admin/Member/External, e a Seed deve ser um número primo.",
        responses = {
            @ApiResponse(responseCode = "200", description = "Validação executada (verifique o campo 'valid')",
                content = @Content(schema = @Schema(implementation = ValidationResult.class))),
            @ApiResponse(responseCode = "400", description = "Parâmetro de solicitação 'token' ausente")
        }
    )
    public ResponseEntity<ValidationResult> validate(
            @Parameter(description = "String JWT a ser validada", required = true,
                       example = "eyJhbGciOiJIUzI1NiJ9.eyJSb2xlIjoiQWRtaW4iLCJTZWVkIjoiNzg0MSIsIk5hbWUiOiJUb25pbmhvIEFyYXVqbyJ9.QY05sIjtrcJnP533kQNk8QXcaleJ1Q01jWY_ZzIZuAg")
            @RequestParam String token) {

        log.info("Solicitação de validação recebida");
        ValidationResult result = validationService.validate(token);
        log.info("Resultado da validação: valid={}", result.isValid());
        return ResponseEntity.ok(result);
    }
}
