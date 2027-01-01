package com.overcode.auth.controller;

import com.overcode.auth.dto.LoginRequest;
import com.overcode.auth.dto.LoginResponse;
import com.overcode.auth.dto.RefreshRequest;
import com.overcode.auth.dto.RegisterRequest;
import com.overcode.auth.service.AuthService;
import com.overcode.auth.service.LogoutService;
import com.overcode.auth.service.TokenRefreshService;
import com.overcode.security.CustomUserDetails;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Slf4j
@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    private final TokenRefreshService tokenRefreshService;

    private final LogoutService logoutService;

    @PostMapping("/register")
    public ResponseEntity<Void> register(
            @Valid @RequestBody RegisterRequest request
    ) {
        authService.register(request);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .build();
    }

    @PostMapping("/login")
    public ResponseEntity<LoginResponse> login(
            @Valid @RequestBody LoginRequest request
    ) {
        return ResponseEntity.ok(authService.login(request));
    }

    @PostMapping("/refresh")
    public ResponseEntity<?> refresh(
            @Valid @RequestBody RefreshRequest request
    ) {
        LoginResponse response =
                tokenRefreshService.refresh(request.refreshToken());

        return ResponseEntity.ok(response);
    }

    @PostMapping("/logout")
    public ResponseEntity<Void> logout(@Valid @RequestBody RefreshRequest request,
                                       @AuthenticationPrincipal Jwt jwt) {
        logoutService.logout(
                request.refreshToken(),
                jwt.getSubject()
        );
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/logout-all")
    public ResponseEntity<Integer> logoutAll(@AuthenticationPrincipal Jwt jwt) {

        return ResponseEntity.ok(logoutService.logoutAll(jwt.getSubject()));
    }

}
