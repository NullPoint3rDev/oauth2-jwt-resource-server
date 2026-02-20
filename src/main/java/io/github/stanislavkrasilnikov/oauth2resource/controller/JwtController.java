package io.github.stanislavkrasilnikov.oauth2resource.controller;

import io.github.stanislavkrasilnikov.oauth2resource.dto.JwtTokenDTO;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
public class JwtController {

    @GetMapping("/me")
    public ResponseEntity<JwtTokenDTO> getDataFromJwt(JwtAuthenticationToken token) {
        JwtTokenDTO dto = new JwtTokenDTO();
        dto.setSub(token.getToken().getClaimAsString("sub"));
        dto.setPreferredUsername(token.getToken().getClaimAsString("preferred_username"));
        return ResponseEntity.ok(dto);
    }

    @GetMapping("/admin")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<String> adminOnly() {
        return ResponseEntity.ok("Admin only");
    }
}
