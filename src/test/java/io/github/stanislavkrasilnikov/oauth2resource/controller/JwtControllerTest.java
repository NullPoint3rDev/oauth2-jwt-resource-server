package io.github.stanislavkrasilnikov.oauth2resource.controller;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.test.web.servlet.MockMvc;

import java.time.Instant;
import java.util.Map;

import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class JwtControllerTest {

    @Autowired
    MockMvc mockMvc;

    @MockBean
    JwtDecoder jwtDecoder;

    @BeforeEach
    void setUp() {
        Instant now = Instant.now();
        Instant expiresAt = now.plusSeconds(3600);
        Map<String, Object> headers = Map.of("alg", "RS256");
        Map<String, Object> claims = Map.of(
                "sub", "test-sub-id",
                "iss", "http://test",
                "iat", now,
                "exp", expiresAt,
                "preferred_username", "testuser"
        );
        Jwt jwt = new Jwt("mock-token", now, expiresAt, headers, claims);
        when(jwtDecoder.decode(anyString())).thenReturn(jwt);
    }

    @Test
    void getDataFromJwt_whenAuthenticated_returnsClaimsFromToken() throws Exception {
        mockMvc.perform(get("/api/me")
                        .header("Authorization", "Bearer any-token"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.sub").value("test-sub-id"))
                .andExpect(jsonPath("$.preferredUsername").value("testuser"));
    }

    @Test
    void getDataFromJwt_whenNoToken_returnsUnauthorized() throws Exception {
        mockMvc.perform(get("/api/me"))
                .andExpect(status().isUnauthorized());
    }
}
