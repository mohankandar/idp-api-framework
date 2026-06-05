package com.idp.framework.security.saml;

import com.idp.framework.security.IdpPrincipal;
import edu.umd.cs.findbugs.annotations.SuppressFBWarnings;
import org.springframework.core.convert.converter.Converter;
import org.springframework.security.authentication.AbstractAuthenticationToken;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.saml2.provider.service.authentication.Saml2Authentication;
import org.springframework.security.saml2.provider.service.authentication.Saml2AuthenticatedPrincipal;

import java.util.*;
import java.util.stream.Collectors;

/**
 * Converts a successful SAML2 authentication into a {@link IdpSamlAuthenticationToken}
 * containing a properly-populated {@link IdpPrincipal}.
 *
 * <p>This converter is the response authentication converter hook point used by Spring Security's
 * {@code saml2Login}. It extracts attributes from the SAML assertion, maps them to a
 * {@code IdpPrincipal}, filters and normalizes roles, and constructs granted authorities.
 */
public class IdpSamlAuthenticationConverter implements
        Converter<Saml2Authentication, AbstractAuthenticationToken> {

    private final SamlProperties samlProperties;

    @SuppressFBWarnings(
            value = "EI_EXPOSE_REP2",
            justification = "SamlProperties is a framework configuration holder intentionally retained for attribute resolution."
    )
    public IdpSamlAuthenticationConverter(SamlProperties samlProperties) {
        this.samlProperties = samlProperties;
    }

    @Override
    public AbstractAuthenticationToken convert(Saml2Authentication saml2Auth) {
        Saml2AuthenticatedPrincipal samlPrincipal =
                (Saml2AuthenticatedPrincipal) saml2Auth.getPrincipal();

        Map<String, List<Object>> attributes = samlPrincipal.getAttributes();
        String authName = samlPrincipal.getName();

        IdpPrincipal principal = mapToPrincipal(attributes, authName);
        Set<GrantedAuthority> authorities = buildAuthorities(attributes);

        return new IdpSamlAuthenticationToken(principal, authorities);
    }

    /**
     * Maps SAML assertion attributes to a IdpPrincipal using the configured AttributeMapping.
     * Missing attributes default to empty string (strings) or empty set (collections).
     * All raw assertion attributes are stored in the IdpPrincipal.attributes map.
     */
    public IdpPrincipal mapToPrincipal(Map<String, List<Object>> attributes, String authName) {
        var mapping = samlProperties.getAttributeMapping();

        String firstName = extractString(attributes, mapping.getFirstName());
        String lastName = extractString(attributes, mapping.getLastName());
        String networkId = resolveNetworkId(attributes, authName);
        Set<String> roles = extractSet(attributes, mapping.getRoles());

        Map<String, Object> allAttributes = flattenAttributes(attributes);

        return new IdpPrincipal(networkId, firstName, lastName, roles, Set.of(), allAttributes);
    }

    /**
     * Resolves the networkId by:
     * <ol>
     *   <li>If networkId attribute is present in assertion (via mapping), use that value</li>
     *   <li>Otherwise use the SAML authentication name</li>
     *   <li>Apply user ID truncation to the resolved value</li>
     * </ol>
     */
    String resolveNetworkId(Map<String, List<Object>> attributes, String authName) {
        var mapping = samlProperties.getAttributeMapping();
        String raw = extractString(attributes, mapping.getNetworkId());
        if (raw.isEmpty()) {
            raw = authName != null ? authName : "";
        }
        return truncateUserId(raw);
    }

    /**
     * Truncates the value at the first occurrence of the configured truncation character.
     * <ul>
     *   <li>If truncation char is empty string → no truncation (return full value)</li>
     *   <li>If truncation char not found in value → return full value</li>
     *   <li>Otherwise → return substring before first occurrence</li>
     * </ul>
     */
    String truncateUserId(String value) {
        if (value == null || value.isEmpty()) {
            return "";
        }
        String truncateAt = samlProperties.getUserIdTruncateAt();
        if (truncateAt == null || truncateAt.isEmpty()) {
            return value;
        }
        int idx = value.indexOf(truncateAt);
        if (idx > 0) {
            return value.substring(0, idx);
        }
        return value;
    }

    /**
     * Builds GrantedAuthority set from SAML roles:
     * <ol>
     *   <li>Extract roles from assertion via configured attribute key</li>
     *   <li>Filter against allowed-roles list (case-insensitive); empty list = accept all</li>
     *   <li>Normalize each role (uppercase, replace non-alphanumeric with underscore)</li>
     *   <li>Prefix with ROLE_</li>
     * </ol>
     */
    public Set<GrantedAuthority> buildAuthorities(Map<String, List<Object>> attributes) {
        var mapping = samlProperties.getAttributeMapping();
        Set<String> rawRoles = extractSet(attributes, mapping.getRoles());
        Set<String> filtered = filterRoles(rawRoles);

        return filtered.stream()
                .map(r -> new SimpleGrantedAuthority("ROLE_" + normalize(r)))
                .collect(Collectors.toUnmodifiableSet());
    }

    /**
     * Filters roles against the allowed-roles list (semicolon-separated).
     * Case-insensitive matching. Empty/null allowed-roles means accept all.
     */
    Set<String> filterRoles(Set<String> roles) {
        String allowedRolesConfig = samlProperties.getAllowedRoles();
        if (allowedRolesConfig == null || allowedRolesConfig.isBlank()) {
            return roles;
        }
        Set<String> allowedUpper = Arrays.stream(allowedRolesConfig.split(";"))
                .map(String::trim)
                .filter(s -> !s.isEmpty())
                .map(s -> s.toUpperCase(Locale.ROOT))
                .collect(Collectors.toSet());

        return roles.stream()
                .filter(r -> allowedUpper.contains(r.toUpperCase(Locale.ROOT)))
                .collect(Collectors.toCollection(LinkedHashSet::new));
    }

    /**
     * Normalizes a role string: trim, uppercase, and replace non-alphanumeric characters
     * (except underscore, colon, dot, and hyphen) with underscore.
     * Consistent with {@link com.idp.framework.security.DefaultJwtAuthoritiesConverter#normalize(String)}.
     */
    static String normalize(String s) {
        return s.trim().replaceAll("[^A-Za-z0-9:_.-]", "_").toUpperCase(Locale.ROOT);
    }

    private String extractString(Map<String, List<Object>> attrs, String key) {
        if (attrs == null || key == null) return "";
        List<Object> values = attrs.get(key);
        if (values == null || values.isEmpty()) return "";
        Object first = values.get(0);
        return first == null ? "" : first.toString();
    }

    private Set<String> extractSet(Map<String, List<Object>> attrs, String key) {
        if (attrs == null || key == null) return Set.of();
        List<Object> values = attrs.get(key);
        if (values == null || values.isEmpty()) return Set.of();
        return values.stream()
                .filter(Objects::nonNull)
                .map(Object::toString)
                .collect(Collectors.toCollection(LinkedHashSet::new));
    }

    private Map<String, Object> flattenAttributes(Map<String, List<Object>> attrs) {
        if (attrs == null) return Map.of();
        Map<String, Object> flat = new LinkedHashMap<>();
        attrs.forEach((k, v) -> {
            if (v != null && !v.isEmpty()) {
                flat.put(k, v.size() == 1 ? v.get(0) : List.copyOf(v));
            }
        });
        return Map.copyOf(flat);
    }
}
