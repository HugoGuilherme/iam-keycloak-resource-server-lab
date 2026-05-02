package com.hugo.iamlab.exception;

import java.io.IOException;
import java.time.Instant;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;

@Component
public class SecurityProblemWriter {

    public void write(
            HttpServletRequest request,
            HttpServletResponse response,
            int status,
            String title,
            String detail
    ) throws IOException {
        response.setStatus(status);
        response.setContentType(MediaType.APPLICATION_PROBLEM_JSON_VALUE);
        response.setCharacterEncoding("UTF-8");

        String body = """
                {"title":"%s","detail":"%s","status":%d,"instance":"%s","timestamp":"%s"}\
                """.formatted(
                escape(title),
                escape(detail),
                status,
                escape(request.getRequestURI()),
                Instant.now()
        );

        response.getWriter().write(body);
    }

    private String escape(String value) {
        if (value == null) {
            return "";
        }

        return value
                .replace("\\", "\\\\")
                .replace("\"", "\\\"")
                .replace("\n", "\\n")
                .replace("\r", "\\r");
    }
}
