package com.challenge.jwtvalidator.controller;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Integration tests covering the 4 official test cases from the challenge specification.
 */
@SpringBootTest
@AutoConfigureMockMvc
@DisplayName("JWT Validation API - Integration Tests")
class JwtValidationControllerTest {

    private static final String ENDPOINT = "/api/v1/jwt/validate";

    // Caso 1: valid JWT → true
    private static final String CASE1_TOKEN =
        "eyJhbGciOiJIUzI1NiJ9" +
        ".eyJSb2xlIjoiQWRtaW4iLCJTZWVkIjoiNzg0MSIsIk5hbWUiOiJUb25pbmhvIEFyYXVqbyJ9" +
        ".QY05sIjtrcJnP533kQNk8QXcaleJ1Q01jWY_ZzIZuAg";

    // Caso 2: invalid JWT structure → false
    private static final String CASE2_TOKEN =
        "eyJhbGciOiJzI1NiJ9" +
        ".dfsdfsfryJSr2xrIjoiQWRtaW4iLCJTZrkIjoiNzg0MSIsIk5hbrUiOiJUb25pbmhvIEFyYXVqbyJ9" +
        ".QY05fsdfsIjtrcJnP533kQNk8QXcaleJ1Q01jWY_ZzIZuAg";

    // Caso 3: Name contains digit → false
    private static final String CASE3_TOKEN =
        "eyJhbGciOiJIUzI1NiJ9" +
        ".eyJSb2xlIjoiRXh0ZXJuYWwiLCJTZWVkIjoiODgwMzciLCJOYW1lIjoiTTRyaWEgT2xpdmlhIn0" +
        ".6YD73XWZYQSSMDf6H0i3-kylz1-TY_Yt6h1cV2Ku-Qs";

    // Caso 4: more than 3 claims → false
    private static final String CASE4_TOKEN =
        "eyJhbGciOiJIUzI1NiJ9" +
        ".eyJSb2xlIjoiTWVtYmVyIiwiT3JnIjoiQlIiLCJTZWVkIjoiMTQ2MjciLCJOYW1lIjoiVmFsZGlyIEFyYW5oYSJ9" +
        ".cmrXV_Flm5mfdpfNUVopY_I2zeJUy4EZ4i3Fea98zvY";

    @Autowired
    private MockMvc mockMvc;

    @Test
    @DisplayName("Caso 1: JWT válido com Admin/7841/Toninho → true")
    void caso1_validJwt_returnsTrue() throws Exception {
        mockMvc.perform(get(ENDPOINT).param("token", CASE1_TOKEN))
               .andExpect(status().isOk())
               .andExpect(jsonPath("$.valid").value(true));
    }

    @Test
    @DisplayName("Caso 2: JWT estruturalmente inválido → false")
    void caso2_invalidJwtStructure_returnsFalse() throws Exception {
        mockMvc.perform(get(ENDPOINT).param("token", CASE2_TOKEN))
               .andExpect(status().isOk())
               .andExpect(jsonPath("$.valid").value(false));
    }

    @Test
    @DisplayName("Caso 3: Name contém dígito (M4ria) → false")
    void caso3_nameWithDigit_returnsFalse() throws Exception {
        mockMvc.perform(get(ENDPOINT).param("token", CASE3_TOKEN))
               .andExpect(status().isOk())
               .andExpect(jsonPath("$.valid").value(false));
    }

    @Test
    @DisplayName("Caso 4: JWT com 4 claims (Org extra) → false")
    void caso4_extraClaim_returnsFalse() throws Exception {
        mockMvc.perform(get(ENDPOINT).param("token", CASE4_TOKEN))
               .andExpect(status().isOk())
               .andExpect(jsonPath("$.valid").value(false));
    }

    @Test
    @DisplayName("Parâmetro token ausente → 400 Bad Request")
    void missingToken_returns400() throws Exception {
        mockMvc.perform(get(ENDPOINT))
               .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("Token nulo/vazio → false")
    void blankToken_returnsFalse() throws Exception {
        mockMvc.perform(get(ENDPOINT).param("token", ""))
               .andExpect(status().isOk())
               .andExpect(jsonPath("$.valid").value(false));
    }
}
