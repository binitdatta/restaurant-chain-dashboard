package com.rcm.dashboard.config;

import com.rcm.dashboard.security.CustomOidcUserService;
import com.rcm.dashboard.security.KeycloakRealmRoleConverter;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.oauth2.client.oidc.web.logout.OidcClientInitiatedLogoutSuccessHandler;
import org.springframework.security.oauth2.client.registration.ClientRegistrationRepository;
import org.springframework.security.oauth2.client.web.DefaultOAuth2AuthorizationRequestResolver;
import org.springframework.security.oauth2.client.web.OAuth2AuthorizationRequestResolver;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.logout.LogoutSuccessHandler;

/**
 * Single Spring Security 6 filter chain that supports both:
 *   1) OAuth2 Client (Authorization Code + PKCE) — powers browser login for the
 *      Thymeleaf manager dashboard UI.
 *   2) OAuth2 Resource Server (JWT bearer) — powers /api/** access for
 *      service-to-service / Postman / external integration calls.
 *
 * Logout is RP-Initiated: /logout clears the local Spring session AND redirects
 * to Keycloak's end_session_endpoint so the browser's Keycloak SSO session is
 * also terminated. Without this, Keycloak's still-active SSO session silently
 * re-authenticates the user on the very next request.
 */
@Configuration
@EnableWebSecurity
@EnableMethodSecurity
@RequiredArgsConstructor
public class SecurityConfig {

    private final CustomOidcUserService customOidcUserService;
    private final KeycloakRealmRoleConverter keycloakRealmRoleConverter;

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http,
                                                   ClientRegistrationRepository clientRegistrationRepository) throws Exception {

        http
                .authorizeHttpRequests(authorize -> authorize
                        .requestMatchers("/css/**", "/js/**", "/images/**", "/webjars/**", "/favicon.ico").permitAll()
                        .requestMatchers("/actuator/health", "/actuator/info").permitAll()
                        .requestMatchers("/api/**").authenticated()
                        .anyRequest().authenticated()
                )
                // ---- OAuth2 Client: Authorization Code + PKCE, drives the Thymeleaf UI login ----
                .oauth2Login(oauth2Login -> oauth2Login
                        .authorizationEndpoint(authorization -> authorization
                                .authorizationRequestResolver(pkceAuthorizationRequestResolver(clientRegistrationRepository)))
                        .userInfoEndpoint(userInfo -> userInfo.oidcUserService(customOidcUserService))
                        .defaultSuccessUrl("/dashboard", true)
                )
                // ---- OAuth2 Resource Server: validates bearer JWTs on /api/** ----
                .oauth2ResourceServer(resourceServer -> resourceServer
                        .jwt(jwt -> jwt.jwtAuthenticationConverter(jwtAuthenticationConverter()))
                )
                // ---- RP-Initiated Logout: also ends the Keycloak SSO session ----
                .logout(logout -> logout
                        .logoutSuccessHandler(oidcLogoutSuccessHandler(clientRegistrationRepository))
                        .invalidateHttpSession(true)
                        .clearAuthentication(true)
                        .deleteCookies("JSESSIONID")
                )
                // /api/** is stateless from the resource-server perspective; CSRF is
                // only relevant for the session-backed Thymeleaf forms.
                .csrf(csrf -> csrf.ignoringRequestMatchers("/api/**"));

        return http.build();
    }

    /**
     * After the local Spring session is cleared, redirect the browser to
     * Keycloak's end_session_endpoint (passing id_token_hint) so Keycloak's
     * own SSO session is terminated too — otherwise the next protected-page
     * request just gets silently re-authenticated against the still-live
     * Keycloak session.
     */
    private LogoutSuccessHandler oidcLogoutSuccessHandler(ClientRegistrationRepository clientRegistrationRepository) {
        OidcClientInitiatedLogoutSuccessHandler handler =
                new OidcClientInitiatedLogoutSuccessHandler(clientRegistrationRepository);
        handler.setPostLogoutRedirectUri("{baseUrl}/dashboard");
        return handler;
    }

    /**
     * Enables PKCE (Proof Key for Code Exchange) on the Authorization Code flow.
     * Required per team standard for all Keycloak-backed OAuth2 clients, whether
     * the client is registered as public or confidential in Keycloak.
     */
    private OAuth2AuthorizationRequestResolver pkceAuthorizationRequestResolver(
            ClientRegistrationRepository clientRegistrationRepository) {
        DefaultOAuth2AuthorizationRequestResolver resolver = new DefaultOAuth2AuthorizationRequestResolver(
                clientRegistrationRepository, "/oauth2/authorization");
        resolver.setAuthorizationRequestCustomizer(
                org.springframework.security.oauth2.client.web.OAuth2AuthorizationRequestCustomizers.withPkce());
        return resolver;
    }

    private JwtAuthenticationConverter jwtAuthenticationConverter() {
        return KeycloakRealmRoleConverter.jwtAuthenticationConverter(keycloakRealmRoleConverter);
    }
}