package com.showroom.showroom_back.infrastructure.adapters.in.rest.controller;

import com.showroom.showroom_back.application.port.input.AuthenticateAdminInputPort;
import com.showroom.showroom_back.application.port.input.dto.AuthenticateAdminCommand;
import com.showroom.showroom_back.infrastructure.adapters.in.rest.dto.request.LoginRequest;
import com.showroom.showroom_back.infrastructure.adapters.in.rest.dto.response.LoginResponse;
import com.showroom.showroom_back.infrastructure.config.JwtAuthenticationFilter;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseCookie;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.Duration;

@RestController
@RequestMapping("/api/admin/auth")
@RequiredArgsConstructor
public class AdminAuthController {

    private final AuthenticateAdminInputPort authenticateAdminInputPort;

    @Value("${jwt.expiration:1800000}")
    private long tokenExpirationMs;

    @Value("${jwt.cookie-secure:true}")
    private boolean cookieSecure;

    @PostMapping("/login")
    public ResponseEntity<LoginResponse> login(@Valid @RequestBody LoginRequest request) {
        String token = authenticateAdminInputPort.execute(
                new AuthenticateAdminCommand(request.email(), request.password())
        );

        ResponseCookie cookie = buildCookie(token, Duration.ofMillis(tokenExpirationMs));

        return ResponseEntity.ok()
                .header(HttpHeaders.SET_COOKIE, cookie.toString())
                .body(new LoginResponse(tokenExpirationMs / 1000));
    }

    @PostMapping("/logout")
    public ResponseEntity<Void> logout() {
        // Max-Age=0 le indica al navegador que borre la cookie
        ResponseCookie expired = buildCookie("", Duration.ZERO);
        return ResponseEntity.noContent()
                .header(HttpHeaders.SET_COOKIE, expired.toString())
                .build();
    }

    private ResponseCookie buildCookie(String value, Duration maxAge) {
        return ResponseCookie.from(JwtAuthenticationFilter.COOKIE_NAME, value)
                .httpOnly(true)
                .secure(cookieSecure)
                .sameSite("Lax")
                .path("/api")
                .maxAge(maxAge)
                .build();
    }
}