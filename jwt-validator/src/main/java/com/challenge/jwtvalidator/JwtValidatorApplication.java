package com.challenge.jwtvalidator;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class JwtValidatorApplication {

    public static void main(String[] args) {
        SpringApplication.run(JwtValidatorApplication.class, args);
    }
    
  //SWAGGER-UI
  //http://localhost:8080/swagger-ui.html
    
  //Parâmetro obrigatório ausente: token
  //http://localhost:8080/api/v1/jwt/validate
}
