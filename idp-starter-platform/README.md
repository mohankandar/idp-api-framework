# Idp :: Starter :: Platform

## Overview

Minimal application foundation: Jackson/ObjectMapper defaults and Bean Validation support.

This starter provides only serialization and validation configuration. Web infrastructure (error handling, correlation, actuator, OpenAPI) is in `idp-starter-web`. Security is in `idp-starter-security`. Observability is in `idp-starter-observability`. Partner/client HTTP configuration is in `idp-starter-partner`.

## What It Provides

- **Jackson ObjectMapper customization**: ISO-8601 dates, fail-on-unknown=false, non-null inclusion, JavaTimeModule
- **Bean Validation support**: via `spring-boot-starter-validation`
- **IdpProperties binding**: shared `idp.app-name` and `idp.logging.masking-enabled`

## Dependencies

- `spring-boot-starter` (core only, NOT web)
- `spring-boot-starter-json`
- `spring-boot-starter-validation`
- `idp-core`
- `idp-autoconfigure`

## Configuration

```yaml
idp:
  app-name: my-service
  logging:
    masking-enabled: true
```

## Usage

```xml
<dependency>
  <groupId>com.idp.framework</groupId>
  <artifactId>idp-starter-platform</artifactId>
</dependency>
```

Most applications will also include `idp-starter-web` for full web support.
