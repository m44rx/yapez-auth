package com.pe.yapez_auth.application.controller;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Map;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import com.pe.yapez_auth.core.service.AuthorizationService;
import com.pe.yapez_auth.domain.entity.TokenData;

@ExtendWith(MockitoExtension.class)
class AuthorizationControllerTest {

    @Mock
    private AuthorizationService authorizationService;

    @InjectMocks
    private AuthorizationController authorizationController;

    @Test
    void generateToken_whenServiceReturnsToken_shouldReturnOkWithTokenData() {
        TokenData tokenData = TokenData.builder()
                .token("generated-token-123")
                .period(Instant.now().plus(1, ChronoUnit.HOURS))
                .build();

        when(authorizationService.generateAuthorizationToken()).thenReturn(tokenData);

        ResponseEntity<TokenData> response = authorizationController.generateToken();

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().getToken()).isEqualTo("generated-token-123");
        verify(authorizationService).generateAuthorizationToken();
    }

    @Test
    void validate_whenTokenIsValid_shouldReturnOkWithSuccessMessage() {
        String bearerToken = "Bearer valid-token-123";

        when(authorizationService.isValid(bearerToken)).thenReturn(true);

        ResponseEntity<?> response = authorizationController.validateToken(bearerToken);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isInstanceOf(Map.class);
        @SuppressWarnings("unchecked")
        Map<String, String> body = (Map<String, String>) response.getBody();
        assertThat(body).containsEntry("success", "Token authorized, valid");
        verify(authorizationService).isValid(bearerToken);
    }

    @Test
    void validate_whenTokenIsInvalid_shouldReturnUnauthorizedWithErrorMessage() {
        String bearerToken = "Bearer invalid-token-123";

        when(authorizationService.isValid(bearerToken)).thenReturn(false);

        ResponseEntity<?> response = authorizationController.validateToken(bearerToken);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.UNAUTHORIZED);
        assertThat(response.getBody()).isInstanceOf(Map.class);
        @SuppressWarnings("unchecked")
        Map<String, String> body = (Map<String, String>) response.getBody();
        assertThat(body).containsEntry("error", "Invalid or expired token");
        verify(authorizationService).isValid(bearerToken);
    }
}
