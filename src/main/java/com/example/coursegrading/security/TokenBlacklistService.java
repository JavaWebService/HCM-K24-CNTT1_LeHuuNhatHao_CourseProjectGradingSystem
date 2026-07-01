package com.example.coursegrading.security;

import java.time.Instant;

public interface TokenBlacklistService {
    void blacklist(String token, Instant expiry);
    boolean isBlacklisted(String token);
}
