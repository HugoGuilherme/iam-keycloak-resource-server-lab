package com.hugo.iamlab.controller;

import com.hugo.iamlab.audit.AuditLogger;
import com.hugo.iamlab.dto.PublicResponse;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.Instant;

@RestController
public class PublicController {

    private final AuditLogger audit;

    public PublicController(AuditLogger audit) {
        this.audit = audit;
    }

    @GetMapping("/api/public")
    public PublicResponse publicEndpoint(HttpServletRequest request) {
        audit.publicAccess(request);
        return new PublicResponse(
                "Public endpoint - no authentication required",
                "spring-api",
                "IAM Lab with Keycloak and Spring Security",
                Instant.now()
        );
    }
}
