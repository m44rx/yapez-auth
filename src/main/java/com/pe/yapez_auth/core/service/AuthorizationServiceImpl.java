package com.pe.yapez_auth.core.service;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Objects;
import java.util.UUID;

import org.springframework.cache.Cache;
import org.springframework.cache.CacheManager;
import org.springframework.cache.annotation.CachePut;
import org.springframework.stereotype.Service;

import com.pe.yapez_auth.domain.entity.TokenData;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
@RequiredArgsConstructor
public class AuthorizationServiceImpl implements AuthorizationService {

    private static final String BEARER_PREFIX = "Bearer ";

    private final CacheManager cacheManager;

    @CachePut(value = "tokens", key = "#result.token")
    @Override
    public TokenData generateAuthorizationToken() {

        String token = UUID.randomUUID().toString();
        Instant timeLimit = Instant.now().plus(1, ChronoUnit.HOURS);

        log.info("Proceso: token generado: {} - hasta {}", token, timeLimit);

        return TokenData.builder()
                .token(token)
                .period(timeLimit)
                .build();

    }

    @Override
    public boolean isValid(String token) {
        String rawToken = extractToken(token);
        if (rawToken == null || rawToken.isBlank()) {
            log.info("Verificacion: token invalido");
            return false;
        }

        log.info("Verificacion: token: {}", rawToken);
        Cache cache = cacheManager.getCache("tokens");
        if (cache != null) {
            TokenData tokenData = cache.get(rawToken, TokenData.class);
            return Objects.nonNull(tokenData)
                    && Objects.nonNull(tokenData.getPeriod())
                    && tokenData.getPeriod().isAfter(Instant.now());
        }
        log.info("Verificacion: token invalido");
        return false;
    }

    private String extractToken(String token) {
        if (token == null) {
            return null;
        }
        if (token.startsWith(BEARER_PREFIX)) {
            return token.substring(BEARER_PREFIX.length()).trim();
        }
        return token.trim();
    }

}
