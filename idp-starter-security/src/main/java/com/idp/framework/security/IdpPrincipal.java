package com.idp.framework.security;

import org.springframework.security.oauth2.jwt.Jwt;

import java.io.Serializable;
import java.util.*;

/**
 * Authenticated principal extracted from JWT claims or API-Key context.
 */
public record IdpPrincipal(
        String networkId,
        String firstName,
        String lastName,
        Set<String> roles,
        Set<String> scopes,
        Map<String, Object> attributes
) implements Serializable {
    public IdpPrincipal {
        roles = roles == null ? Set.of() : Set.copyOf(roles);
        scopes = scopes == null ? Set.of() : Set.copyOf(scopes);
        attributes = attributes == null ? Map.of() : Map.copyOf(attributes);
    }

    /**
     * Extract IdpPrincipal from a JWT token using configured claim mappings.
     */
    public static IdpPrincipal fromJwt(Jwt jwt, SecurityProperties props) {
        var c = props.getClaims();
        Map<String, Object> cl = jwt.getClaims();

        String netId = asString(cl.getOrDefault(c.getNetworkId(), jwt.getSubject()));
        String firstName = asString(cl.getOrDefault(c.getFirstName(), ""));
        String lastName = asString(cl.getOrDefault(c.getLastName(), ""));

        Set<String> roles = toSet(cl.get(c.getRoles()));
        Set<String> scopes = toSet(cl.get(c.getScopes()));

        return new IdpPrincipal(netId, firstName, lastName, roles, scopes, cl);
    }

    private static String asString(Object o) {
        return o == null ? "" : String.valueOf(o);
    }

    @SuppressWarnings("unchecked")
    private static Set<String> toSet(Object v) {
        if (v == null) return Set.of();
        if (v instanceof String s) {
            if (s.contains(" ")) return new LinkedHashSet<>(Arrays.asList(s.split("\\s+")));
            if (s.contains(",")) return new LinkedHashSet<>(Arrays.asList(s.split(",")));
            return Set.of(s);
        }
        if (v instanceof Collection<?> c) {
            LinkedHashSet<String> out = new LinkedHashSet<>();
            for (Object e : c) out.add(String.valueOf(e));
            return out;
        }
        return Set.of(String.valueOf(v));
    }
}
