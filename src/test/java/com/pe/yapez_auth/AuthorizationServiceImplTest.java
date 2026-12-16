package com.pe.yapez_auth;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import java.time.Instant;
import java.time.temporal.ChronoUnit;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.cache.Cache;
import org.springframework.cache.CacheManager;

import com.pe.yapez_auth.core.service.AuthorizationServiceImpl;
import com.pe.yapez_auth.domain.entity.TokenData;

@ExtendWith(MockitoExtension.class)
class AuthorizationServiceImplTest {

    @Mock
    private CacheManager cacheManager;

    @Mock
    private Cache cache;

    @InjectMocks
    private AuthorizationServiceImpl authorizationService;

    @Test
    void generateAuthorizationToken_shouldGenerateTokenWithFutureExpiration() {
        TokenData result = authorizationService.generateAuthorizationToken();

        assertThat(result).isNotNull();
        assertThat(result.getToken()).isNotBlank();
        assertThat(result.getPeriod()).isNotNull();
        assertThat(result.getPeriod()).isAfter(Instant.now());
    }

    @Test
    void isValid_whenValidTokenProvided_shouldReturnTrue() {
        String token = "valid-token-123";
        TokenData validTokenData = TokenData.builder()
                .token(token)
                .period(Instant.now().plus(1, ChronoUnit.HOURS))
                .build();

        when(cacheManager.getCache("tokens")).thenReturn(cache);
        when(cache.get(token, TokenData.class)).thenReturn(validTokenData);

        boolean result = authorizationService.isValid(token);

        assertThat(result).isTrue();
        verify(cacheManager).getCache("tokens");
        verify(cache).get(token, TokenData.class);
    }

    @Test
    void isValid_whenTokenHasBearerPrefix_shouldProcessAndReturnTrue() {
        String rawToken = "valid-token-123";
        String bearerToken = "Bearer " + rawToken;
        TokenData validTokenData = TokenData.builder()
                .token(rawToken)
                .period(Instant.now().plus(1, ChronoUnit.HOURS))
                .build();

        when(cacheManager.getCache("tokens")).thenReturn(cache);
        when(cache.get(rawToken, TokenData.class)).thenReturn(validTokenData);

        boolean result = authorizationService.isValid(bearerToken);

        assertThat(result).isTrue();
        verify(cache).get(rawToken, TokenData.class);
    }

    @Test
    void isValid_whenTokenIsExpired_shouldReturnFalse() {
        String token = "expired-token-123";
        TokenData expiredTokenData = TokenData.builder()
                .token(token)
                .period(Instant.now().minus(1, ChronoUnit.HOURS))
                .build();

        when(cacheManager.getCache("tokens")).thenReturn(cache);
        when(cache.get(token, TokenData.class)).thenReturn(expiredTokenData);

        boolean result = authorizationService.isValid(token);

        assertThat(result).isFalse();
    }

    @Test
    void isValid_whenTokenIsNotInCache_shouldReturnFalse() {
        when(cacheManager.getCache("tokens")).thenReturn(cache);
        when(cache.get("unknown-token", TokenData.class)).thenReturn(null);

        boolean result = authorizationService.isValid("unknown-token");

        assertThat(result).isFalse();
    }

    @Test
    void isValid_whenTokenDataHasNoPeriod_shouldReturnFalse() {
        TokenData tokenData = TokenData.builder().token("token-without-period").build();

        when(cacheManager.getCache("tokens")).thenReturn(cache);
        when(cache.get("token-without-period", TokenData.class)).thenReturn(tokenData);

        boolean result = authorizationService.isValid("token-without-period");

        assertThat(result).isFalse();
    }

    @Test
    void isValid_whenCacheIsNotFound_shouldReturnFalse() {
        when(cacheManager.getCache("tokens")).thenReturn(null);

        boolean result = authorizationService.isValid("any-token");

        assertThat(result).isFalse();
    }

    @Test
    void isValid_whenTokenIsNull_shouldReturnFalse() {
        boolean result = authorizationService.isValid(null);

        assertThat(result).isFalse();
        verifyNoInteractions(cacheManager);
    }

    @Test
    void isValid_whenTokenIsBlank_shouldReturnFalse() {
        boolean result = authorizationService.isValid("   ");

        assertThat(result).isFalse();
        verifyNoInteractions(cacheManager);
    }
}
