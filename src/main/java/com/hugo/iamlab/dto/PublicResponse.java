package com.hugo.iamlab.dto;

import java.time.Instant;

public record PublicResponse(
        String message,
        String application,
        String project,
        Instant timestamp
) {
}