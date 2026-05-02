package com.hugo.iamlab.audit;

import jakarta.servlet.http.HttpServletRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Component;

@Component
public class AuditLogger {

    private static final Logger log = LoggerFactory.getLogger(AuditLogger.class);

    public void publicAccess(HttpServletRequest request) {
        log.info("AUDIT public_access path={} method={}", request.getRequestURI(), request.getMethod());
    }

    public void protectedAccess(Authentication authentication, HttpServletRequest request) {
        log.info(
                "AUDIT protected_access username={} path={} method={}",
                username(authentication),
                request.getRequestURI(),
                request.getMethod()
        );
    }

    public void authenticationRequired(HttpServletRequest request) {
        log.warn("AUDIT authentication_required path={} method={}", request.getRequestURI(), request.getMethod());
    }

    public void accessDenied(Authentication authentication, HttpServletRequest request) {
        log.warn(
                "AUDIT access_denied username={} path={} method={}",
                username(authentication),
                request.getRequestURI(),
                request.getMethod()
        );
    }

    private String username(Authentication authentication) {
        if (authentication == null || authentication.getName() == null) {
            return "anonymous";
        }

        return authentication.getName();
    }
}
