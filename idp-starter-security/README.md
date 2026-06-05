# Idp :: Starter :: Security

## Overview

Inbound JWT, API Key, and SAML authentication with fail-closed mode validation.

Security does NOT own outbound token propagation — that responsibility belongs to `idp-starter-partner`.

## What It Provides

### Mode-Based Authentication
- `SecurityMode` — enum: NONE, API_KEY, JWT
- `SecurityAutoConfiguration` — single deterministic SecurityFilterChain switching on `idp.security.mode`
- `SecurityModeValidator` — fail-closed startup validation (mode=none blocked in prod)

### Filters & Auth
- `ApiKeyAuthFilter` — validates API key header against configured client registry
- JWT resource server via Spring Security OAuth2

### JWT / Authorities
- `DefaultJwtAuthoritiesConverter` — maps JWT claims to `GrantedAuthority`
- `JwtAuthoritiesConverter` — interface for custom claim-to-authority mapping
- `IdpPrincipal` — typed principal record (networkId, firstName, lastName, roles, scopes)

### Method Security
- `MethodSecurityAutoConfiguration` — enables `@PreAuthorize` / `@PostAuthorize`

### Error Responses
- `IdpAuthenticationEntryPoint` — consistent 401 JSON error response
- `IdpAccessDeniedHandler` — consistent 403 JSON error response

### Token Endpoint (Dev/Test)
- Development token endpoint for generating test JWTs (conditional on `idp.security.token-endpoint.enabled=true`)

## Configuration

```yaml
idp:
  security:
    enabled: true
    mode: jwt                         # none | api-key | jwt
    allow-insecure-mode: false        # must be true for mode=none in prod
    permit-paths:                     # preferred property
      - /actuator/health
      - /actuator/info
      - /swagger-ui/**
      - /v3/api-docs/**
    api-key:
      enabled: true
      header: X-API-Key
      clients:
        my-client:
          keys:
            - ${API_KEY_SECRET}
```

## Usage

```xml
<dependency>
    <groupId>com.idp.framework</groupId>
    <artifactId>idp-starter-security</artifactId>
</dependency>
```
