package com.hugo.iamlab.exception;

import java.io.IOException;

import com.hugo.iamlab.audit.AuditLogger;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.access.AccessDeniedHandler;
import org.springframework.stereotype.Component;

@Component
public class RestAccessDeniedHandler implements AccessDeniedHandler {

    private final AuditLogger audit;
    private final SecurityProblemWriter problems;

    public RestAccessDeniedHandler(AuditLogger audit, SecurityProblemWriter problems) {
        this.audit = audit;
        this.problems = problems;
    }

    @Override
    public void handle(
            HttpServletRequest request,
            HttpServletResponse response,
            AccessDeniedException accessDeniedException
    ) throws IOException, ServletException {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        audit.accessDenied(authentication, request);
        problems.write(
                request,
                response,
                HttpStatus.FORBIDDEN.value(),
                "Acesso negado",
                "O token é válido, mas não possui a role necessária para acessar este recurso"
        );
    }
}
