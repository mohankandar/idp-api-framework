package com.idp.framework.security.saml;

import com.idp.framework.security.IdpPrincipal;
import org.springframework.security.authentication.AbstractAuthenticationToken;
import org.springframework.security.core.GrantedAuthority;

import java.util.Collection;

/**
 * Authentication token for SAML-authenticated users.
 * Wraps a {@link IdpPrincipal} produced by the SAML assertion converter.
 */
public class IdpSamlAuthenticationToken extends AbstractAuthenticationToken {

    private final IdpPrincipal principal;

    public IdpSamlAuthenticationToken(IdpPrincipal principal,
                                      Collection<? extends GrantedAuthority> authorities) {
        super(authorities);
        this.principal = principal;
        setAuthenticated(true);
    }

    @Override
    public Object getPrincipal() {
        return principal;
    }

    @Override
    public Object getCredentials() {
        return "";
    }
}
