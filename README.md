# Idp API Framework

A modular, configuration-driven enterprise application platform for Java 21 and Spring Boot 3.5.9.

Each capability is an independent, optional starter. Include only what your application needs.

## Module Structure

```
idp-api-framework/
├── idp-bom                         # Dependency version management (BOM)
├── idp-build-config                # Checkstyle/SpotBugs shared configuration
├── idp-parent                      # Plugin configuration, profiles, enforcement
│
├── idp-core                        # Spring-free contracts: ApiResponse, ErrorDetail, AuditEvent, StorageService
├── idp-autoconfigure               # Shared app-level properties (IdpProperties) + Clock
├── idp-logging-config              # Structured JSON logging (logback-spring.xml)
├── idp-data-jpa                    # JPA helpers (auditing, paging, specs)
│
├── idp-starter-platform            # Jackson/ObjectMapper defaults, Bean Validation
├── idp-starter-web                 # Error handling, Correlation ID, Actuator, HTTP headers
├── idp-starter-security            # JWT, API-Key, SAML authentication (mode-based, fail-closed)
├── idp-starter-data                # JPA, JDBC, Liquibase, optional Redis
├── idp-starter-audit               # Audit event publishing (log/database/event modes)
├── idp-starter-observability       # Metrics, performance AOP, tracing config
├── idp-starter-storage             # Generic file storage (local, MinIO, S3 providers)
├── idp-starter-identity-client     # Identity resolution from JWT/HTTP
├── idp-starter-partner             # REST partner integration (WebClient, Feign, OAuth2)
├── idp-starter-soap-partner        # SOAP partner integration (CXF)
│
├── idp-starter-test                # Test utilities, doubles, jqwik PBT support
└── idp-demo-service                # Reference implementation
```

## Quick Start

Add the starters your application needs:

```xml
<dependencies>
    <dependency>
        <groupId>com.idp.framework</groupId>
        <artifactId>idp-starter-web</artifactId>
    </dependency>
    <dependency>
        <groupId>com.idp.framework</groupId>
        <artifactId>idp-starter-security</artifactId>
    </dependency>
    <dependency>
        <groupId>com.idp.framework</groupId>
        <artifactId>idp-starter-data</artifactId>
    </dependency>
</dependencies>
```

Configure via `application.yml`:

```yaml
idp:
  security:
    mode: jwt
    permit-paths:
      - /actuator/health
      - /swagger-ui/**
  audit:
    enabled: true
    mode: log
  storage:
    enabled: true
    provider: local
    local:
      base-path: ./storage
```

## Configuration Reference

All framework properties live under the `idp.*` namespace. Each starter owns its own properties.

| Starter | Properties Prefix | Key Properties |
|---|---|---|
| platform | `idp.app-name`, `idp.logging.*` | appName, masking-enabled |
| web | `idp.web.*` | enabled, error-handling.enabled |
| security | `idp.security.*` | enabled, mode (none/api-key/jwt), allow-insecure-mode, permit-paths |
| data | `idp.data.*` | redis.enabled |
| audit | `idp.audit.*` | enabled, mode (log/database/event), fail-on-error |
| observability | `idp.observability.*` | enabled, metrics.enabled, tracing.enabled |
| storage | `idp.storage.*` | enabled, provider (local/minio/s3), local.base-path |

## Security Modes

| Mode | Description | Production Behavior |
|---|---|---|
| `jwt` | Validates JWT tokens (issuer, audience, signature) | Default. Fails if not configured. |
| `api-key` | Validates API keys from configured client registry | Fails if no clients configured. |
| `none` | Permits all requests (dev only) | **BLOCKED** in prod/staging unless `allow-insecure-mode=true` |

Security is **fail-closed**: misconfiguration causes startup failure with a clear error message.

## What NOT to Put in IDP

This framework provides generic enterprise infrastructure. Do not add:

- Product-specific business logic (document processing, OCR, AI, redaction, workflows)
- Tenant-specific rules or policies
- Product-specific event names or status codes
- Domain models for specific applications
- Vault, review, or approval workflows

Consuming applications own their business domain. The framework provides only cross-cutting infrastructure.

## Approved Baseline

- **Java**: 21
- **Spring Boot**: 3.5.9
- **Build**: Maven
- **Package namespace**: `com.idp.framework.*`

## Development

```bash
# Full build with tests
mvn clean verify

# Compile only (fast check)
mvn clean compile

# Skip static analysis for local dev
mvn clean verify -Dcheckstyle.skip=true -Dspotbugs.skip=true
```

## Consuming Application Guidance

Use the framework starters at the API, infrastructure, and integration edges of a consuming application. Keep business domain modules independent from framework implementation details where practical.

Recommended baseline starters for a typical secure service:

```xml
<dependency>
    <groupId>com.idp.framework</groupId>
    <artifactId>idp-starter-web</artifactId>
</dependency>
<dependency>
    <groupId>com.idp.framework</groupId>
    <artifactId>idp-starter-security</artifactId>
</dependency>
<dependency>
    <groupId>com.idp.framework</groupId>
    <artifactId>idp-starter-data</artifactId>
</dependency>
<dependency>
    <groupId>com.idp.framework</groupId>
    <artifactId>idp-starter-audit</artifactId>
</dependency>
<dependency>
    <groupId>com.idp.framework</groupId>
    <artifactId>idp-starter-observability</artifactId>
</dependency>
```

Only include optional starters such as storage, identity-client, partner, or SOAP partner when the consuming application actually needs those capabilities.
