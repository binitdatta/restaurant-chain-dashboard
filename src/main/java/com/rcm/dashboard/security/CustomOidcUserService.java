package com.rcm.dashboard.security;

import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.client.oidc.userinfo.OidcUserRequest;
import org.springframework.security.oauth2.client.oidc.userinfo.OidcUserService;
import org.springframework.security.oauth2.client.userinfo.OAuth2UserService;
import org.springframework.security.oauth2.core.OAuth2AuthenticationException;
import org.springframework.security.oauth2.core.oidc.user.DefaultOidcUser;
import org.springframework.security.oauth2.core.oidc.user.OidcUser;
import org.springframework.stereotype.Service;

import java.util.Collection;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Set;

/**
 * Extends the default OIDC user service so that browser-session logins
 * (Authorization Code + PKCE flow through the Thymeleaf UI) get the same
 * "realm_access.roles" -> ROLE_* mapping that the Resource Server applies
 * to bearer-token API calls. Roles always come from Keycloak's ID token,
 * never from any client-supplied or in-app source.
 */
@Service
public class CustomOidcUserService extends OidcUserService {

    private static final String REALM_ACCESS_CLAIM = "realm_access";
    private static final String ROLES_CLAIM = "roles";
    private static final String ROLE_PREFIX = "ROLE_";

    @Override
    public OidcUser loadUser(OidcUserRequest userRequest) throws OAuth2AuthenticationException {
        OidcUser oidcUser = super.loadUser(userRequest);

        Set<GrantedAuthority> authorities = new LinkedHashSet<>(oidcUser.getAuthorities());
        authorities.addAll(extractRealmRoleAuthorities(oidcUser.getClaims()));

        return new DefaultOidcUser(authorities, oidcUser.getIdToken(), oidcUser.getUserInfo(), "preferred_username");
    }

    @SuppressWarnings("unchecked")
    private Set<GrantedAuthority> extractRealmRoleAuthorities(Map<String, Object> claims) {
        Set<GrantedAuthority> authorities = new LinkedHashSet<>();
        Object realmAccessClaim = claims.get(REALM_ACCESS_CLAIM);
        if (realmAccessClaim instanceof Map<?, ?> realmAccess) {
            Object rolesClaim = realmAccess.get(ROLES_CLAIM);
            if (rolesClaim instanceof Collection<?> roles) {
                for (Object role : roles) {
                    authorities.add(new SimpleGrantedAuthority(ROLE_PREFIX + role.toString().toUpperCase()));
                }
            }
        }
        return authorities;
    }
}
