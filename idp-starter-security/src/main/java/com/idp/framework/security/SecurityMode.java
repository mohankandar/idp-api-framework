package com.idp.framework.security;

/**
 * Security authentication mode. Spring Boot binds case-insensitively,
 * so {@code Idp.security.mode=none}, {@code Idp.security.mode=NONE},
 * and {@code Idp.security.mode=None} all resolve to {@link #NONE}.
 */
public enum SecurityMode {

    /** No authentication. Blocked in production-like profiles unless allow-insecure-mode=true. */
    NONE,

    /** API key authentication via configurable header. */
    API_KEY,

    /** JWT (OAuth2 Resource Server) authentication. */
    JWT
}
