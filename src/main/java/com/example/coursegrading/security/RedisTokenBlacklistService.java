package com.example.coursegrading.security;

import org.springframework.context.annotation.Profile;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.Instant;

@Service
@Profile("redis")
public class RedisTokenBlacklistService implements TokenBlacklistService {
    private final StringRedisTemplate redisTemplate;

    public RedisTokenBlacklistService(StringRedisTemplate redisTemplate) {
        this.redisTemplate = redisTemplate;
    }

    @Override
    public void blacklist(String token, Instant expiry) {
        Duration ttl = Duration.between(Instant.now(), expiry);
        if (!ttl.isNegative() && !ttl.isZero()) {
            redisTemplate.opsForValue().set("blacklist:" + token, "1", ttl);
        }
    }

    @Override
    public boolean isBlacklisted(String token) {
        return Boolean.TRUE.equals(redisTemplate.hasKey("blacklist:" + token));
    }
}
