package com.hugo.iamlab.controller;

import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import com.hugo.iamlab.audit.AuditLogger;
import com.hugo.iamlab.dto.AccessResponse;
import com.hugo.iamlab.security.SecurityDtoMapper;
import jakarta.servlet.http.HttpServletRequest;

@RestController
public class UserProfileController {

    private final AuditLogger audit;

    public UserProfileController(AuditLogger audit) {
        this.audit = audit;
    }

    @GetMapping("/api/user/profile")
    public AccessResponse profile(Authentication authentication, HttpServletRequest request) {
        audit.protectedAccess(authentication, request);
        return SecurityDtoMapper.accessResponse("User endpoint - requires USER or ADMIN role", authentication);
    }
}
