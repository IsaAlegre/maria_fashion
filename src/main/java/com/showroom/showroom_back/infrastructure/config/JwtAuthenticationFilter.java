package com.showroom.showroom_back.infrastructure.config;

import com.showroom.showroom_back.domain.shared.valueobjects.AdminEmail;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.filter.OncePerRequestFilter;
import org.springframework.web.util.WebUtils;

import java.io.IOException;
import java.util.List;

@RequiredArgsConstructor
@Slf4j
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    public static final String COOKIE_NAME = "ADMIN_TOKEN";

    private static final SimpleGrantedAuthority ROLE_ADMIN = new SimpleGrantedAuthority("ROLE_ADMIN");

    private final JwtTokenProvider jwtTokenProvider;

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {

        Cookie cookie = WebUtils.getCookie(request, COOKIE_NAME);

        if (cookie != null) {
            String token = cookie.getValue();
            try {
                if (jwtTokenProvider.isValid(token)) {
                    AdminEmail email = jwtTokenProvider.getEmailFromToken(token);
                    SecurityContextHolder.getContext().setAuthentication(
                            new UsernamePasswordAuthenticationToken(email.value(), null, List.of(ROLE_ADMIN))
                    );
                }
            } catch (Exception e) {
                // Token inválido o vencido: sigue sin autenticación y Spring responde 401 si la ruta lo exige
                log.warn("Could not authenticate request from cookie: {}", e.getMessage());
            }
        }

        filterChain.doFilter(request, response);
    }
}