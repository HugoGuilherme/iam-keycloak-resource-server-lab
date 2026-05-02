package com.hugo.iamlab.exception;

import java.io.IOException;

import com.hugo.iamlab.audit.AuditLogger;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.stereotype.Component;

@Component
public class RestAuthenticationEntryPoint implements AuthenticationEntryPoint {

    private final AuditLogger audit;
    private final SecurityProblemWriter problems;

    public RestAuthenticationEntryPoint(AuditLogger audit, SecurityProblemWriter problems) {
        this.audit = audit;
        this.problems = problems;
    }

    @Override
    public void commence(
            HttpServletRequest request,
            HttpServletResponse response,
            AuthenticationException authException
    ) throws IOException, ServletException {
        audit.authenticationRequired(request);
        problems.write(
                request,
                response,
                HttpStatus.UNAUTHORIZED.value(),
                "Não autenticado",
                "Envie um token Bearer JWT válido emitido pelo Keycloak"
        );
    }
}
