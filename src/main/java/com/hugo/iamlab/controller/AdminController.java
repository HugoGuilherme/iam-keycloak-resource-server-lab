package com.hugo.iamlab.controller;

import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import com.hugo.iamlab.audit.AuditLogger;
import com.hugo.iamlab.dto.AccessResponse;
import com.hugo.iamlab.security.SecurityDtoMapper;
import jakarta.servlet.http.HttpServletRequest;

@RestController
public class AdminController {

    private final AuditLogger audit;

    public AdminController(AuditLogger audit) {
        this.audit = audit;
    }

    @GetMapping("/api/admin/dashboard")
    public AccessResponse dashboard(Authentication authentication, HttpServletRequest request) {
        audit.protectedAccess(authentication, request);
        return SecurityDtoMapper.accessResponse("Admin endpoint - requires ADMIN role", authentication);
    }
}
