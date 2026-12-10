package com.showroom.showroom_back.infrastructure.config;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.web.csrf.CsrfToken;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

/**
 * Spring genera el token CSRF de forma diferida: la cookie XSRF-TOKEN solo se escribe
 * si alguien pide el valor. Este filtro lo pide en cada request, así la cookie
 * llega al frontend antes del primer POST (por ejemplo, el login).
 *
 * No es @Component a propósito: si fuera bean, Spring Boot lo registraría dos veces.
 */
public class CsrfCookieFilter extends OncePerRequestFilter {

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {
        CsrfToken csrfToken = (CsrfToken) request.getAttribute(CsrfToken.class.getName());
        if (csrfToken != null) {
            csrfToken.getToken();
        }
        filterChain.doFilter(request, response);
    }
}