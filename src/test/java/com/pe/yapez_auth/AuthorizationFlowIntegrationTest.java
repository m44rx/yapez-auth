package com.pe.yapez_auth;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import com.pe.yapez_auth.core.service.AuthorizationService;
import com.pe.yapez_auth.domain.entity.TokenData;

@SpringBootTest
class AuthorizationFlowIntegrationTest {

    @Autowired
    private AuthorizationService authorizationService;

    @Test
    void generateAndValidateToken_shouldUseCacheThroughSpringProxy() {
        TokenData tokenData = authorizationService.generateAuthorizationToken();

        assertThat(tokenData).isNotNull();
        assertThat(tokenData.getToken()).isNotBlank();
        assertThat(authorizationService.isValid("Bearer " + tokenData.getToken())).isTrue();
    }

    @Test
    void isValid_whenTokenWasNotGenerated_shouldReturnFalse() {
        assertThat(authorizationService.isValid("Bearer token-desconocido")).isFalse();
    }
}
