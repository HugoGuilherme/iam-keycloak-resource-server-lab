package com.hugo.iamlab.security;

import java.util.Collections;
import java.util.List;
import java.util.Optional;

import com.hugo.iamlab.dto.AccessResponse;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;

public final class SecurityDtoMapper {

    private SecurityDtoMapper() {
    }

    public static List<String> roles(Authentication authentication) {
        return authentication.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .sorted()
                .toList();
    }

    public static AccessResponse accessResponse(String message, Authentication authentication) {
        Jwt jwt = jwt(authentication)
                .orElseThrow(() -> new IllegalArgumentException("Autenticação JWT não encontrada"));

        return new AccessResponse(
                message,
                jwt.getSubject(),
                claim(jwt, "preferred_username"),
                claim(jwt, "email"),
                claim(jwt, "name"),
                jwt.getIssuer() == null ? null : jwt.getIssuer().toString(),
                jwt.getAudience() == null ? Collections.emptyList() : jwt.getAudience(),
                roles(authentication),
                jwt.getIssuedAt(),
                jwt.getExpiresAt(),
                java.time.Instant.now()
        );
    }

    private static Optional<Jwt> jwt(Authentication authentication) {
        if (authentication instanceof JwtAuthenticationToken jwtAuthentication) {
            return Optional.of(jwtAuthentication.getToken());
        }

        Object principal = authentication.getPrincipal();
        if (principal instanceof Jwt jwt) {
            return Optional.of(jwt);
        }

        return Optional.empty();
    }

    private static String claim(Jwt jwt, String name) {
        return jwt.getClaimAsString(name);
    }
}
