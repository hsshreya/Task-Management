package com.shreya.tasks.gateway.filter;

import io.jsonwebtoken.Claims;
import jakarta.servlet.*;
import jakarta.servlet.http.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.util.Collections;
import java.util.Enumeration;
import java.util.HashMap;
import java.util.Map;

@Component
@Order(1)
@RequiredArgsConstructor
@Slf4j
public class JwtAuthFilter implements Filter {

    private final JwtValidator jwtValidator;

    // Paths that bypass JWT validation
    private static final java.util.Set<String> PUBLIC_PATHS = java.util.Set.of(
            "/api/auth/login",
            "/api/auth/register",
            "/actuator/health"
    );

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {

        HttpServletRequest  req  = (HttpServletRequest)  request;
        HttpServletResponse resp = (HttpServletResponse) response;

        String path = req.getRequestURI();

        // Allow public endpoints through
        if (PUBLIC_PATHS.stream().anyMatch(path::startsWith)) {
            chain.doFilter(request, response);
            return;
        }

        // Extract and validate token
        String header = req.getHeader("Authorization");
        if (header == null || !header.startsWith("Bearer ")) {
            resp.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            resp.getWriter().write("{\"error\":\"Missing or invalid Authorization header\"}");
            return;
        }

        String token = header.substring(7);
        if (!jwtValidator.isValid(token)) {
            resp.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            resp.getWriter().write("{\"error\":\"Invalid or expired token\"}");
            return;
        }

        // Inject user context headers for downstream services
        Claims claims = jwtValidator.validate(token);
        MutableHttpServletRequest mutableReq = new MutableHttpServletRequest(req);
        mutableReq.putHeader("X-User-Id",   claims.get("userId", String.class));
        mutableReq.putHeader("X-User-Email", claims.getSubject());
        mutableReq.putHeader("X-User-Name", claims.get("fullName", String.class));
        mutableReq.putHeader("X-User-Role", claims.get("role", String.class));

        chain.doFilter(mutableReq, response);
    }

    /** Wrapper that allows adding headers to an immutable HttpServletRequest */
    private static class MutableHttpServletRequest extends HttpServletRequestWrapper {
        private final Map<String, String> customHeaders = new HashMap<>();

        MutableHttpServletRequest(HttpServletRequest request) { super(request); }

        void putHeader(String name, String value) {
            if (value != null) customHeaders.put(name, value);
        }

        @Override
        public String getHeader(String name) {
            String custom = customHeaders.get(name);
            return custom != null ? custom : super.getHeader(name);
        }

        @Override
        public Enumeration<String> getHeaderNames() {
            java.util.List<String> names = Collections.list(super.getHeaderNames());
            names.addAll(customHeaders.keySet());
            return Collections.enumeration(names);
        }
    }
}
