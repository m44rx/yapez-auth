package com.pe.yapez_auth.application.controller;

import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.pe.yapez_auth.core.service.AuthorizationService;
import com.pe.yapez_auth.domain.entity.TokenData;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/auth")
public class AuthorizationController {

    private final AuthorizationService authorizationService;

    @PostMapping("/generate-token")
    public ResponseEntity<TokenData> generateToken() {
        log.info("Inicia proceso generar Token...");
        return ResponseEntity.ok(authorizationService.generateAuthorizationToken());
    }

    @GetMapping("/validate")
    public ResponseEntity<?> validateToken(
            @RequestHeader(name = "Authorization") String bearerToken) {
        log.info("Inicia proceso validar Token...");

        boolean valid = authorizationService.isValid(bearerToken);

        if (Boolean.TRUE.equals(valid)) {
            return ResponseEntity
                    .status(HttpStatus.OK.value())
                    .body(Map.of("success", "Token authorized, valid"));
        }

        return ResponseEntity
                .status(HttpStatus.UNAUTHORIZED.value())
                .body(Map.of("error", "Invalid or expired token"));
    }

}
