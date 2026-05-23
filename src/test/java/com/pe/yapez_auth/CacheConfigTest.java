package com.pe.yapez_auth;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.springframework.cache.CacheManager;
import org.springframework.cache.caffeine.CaffeineCacheManager;

import com.github.benmanes.caffeine.cache.Caffeine;
import com.pe.yapez_auth.core.config.CacheConfig;

class CacheConfigTest {

    private final CacheConfig cacheConfig = new CacheConfig();

    @Test
    void shouldReturnCaffeineBuilderConfigured() {
        Caffeine<Object, Object> caffeine = cacheConfig.configCaffeine();
        assertThat(caffeine).isNotNull();
    }

    @Test
    void shouldReturnCaffeineCacheManagerWithTokensCache() {
        Caffeine<Object, Object> caffeine = cacheConfig.configCaffeine();
        CacheManager cacheManager = cacheConfig.cacheManager(caffeine);

        assertThat(cacheManager).isNotNull();
        assertThat(cacheManager).isInstanceOf(CaffeineCacheManager.class);
        assertThat(cacheManager.getCacheNames()).contains("tokens");
    }
}