# Idp :: Starter :: Test

Test utilities, doubles, matchers, and PBT support for Idp framework consumers.

## Artifact

```xml
<dependency>
    <groupId>com.idp.framework</groupId>
    <artifactId>idp-starter-test</artifactId>
    <scope>test</scope>
</dependency>
```

## Provides

- **Test annotations**: `@IdpWebMvcTest`, `@IdpIntegrationTest`, `@IdpServiceTest`
- **Security helpers**: `IdpTestAuth` — JWT/API-key mock request post-processors
- **MVC matchers**: `IdpMvcResultMatchers` — error response assertions
- **Audit double**: `InMemoryAuditEventPublisher` — captures events for assertions
- **Storage double**: `InMemoryStorageService` — in-memory map-based storage
- **PBT support**: jqwik 1.8.4 dependency for property-based testing
- **JSON assertions**: json-unit-assertj
- **Async assertions**: awaitility
