package com.hugo.iamlab.dto;

import java.time.Instant;
import java.util.List;

public record AccessResponse(
        String message,
        String subject,
        String username,
        String email,
        String name,
        String issuer,
        List<String> audience,
        List<String> roles,
        Instant issuedAt,
        Instant expiresAt,
        Instant timestamp
) {
}
