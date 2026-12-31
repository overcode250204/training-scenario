package com.overcode.auth.service;

import com.overcode.auth.dto.LoginResponse;
import com.overcode.exception.RefreshTokenReuseException;
import com.overcode.security.CustomUserDetails;
import com.overcode.security.JwtService;
import com.overcode.security.RefreshTokenService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.stereotype.Service;

import java.util.Set;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class TokenRefreshService {

    private final RefreshTokenService refreshTokenService;
    private final JwtService jwtService;
    private final UserDetailsService userDetailsService;

    public LoginResponse refresh(String rawRefreshToken) {

        // 1. Rotate refresh token
        RefreshTokenService.RotationResult result =
                refreshTokenService.rotateToken(rawRefreshToken);

        // 2. Detect token reuse
        // rotateToken() đã hoàn thành transaction trước khi tới đây.
        if (result.reuseDetected()) {
            throw new RefreshTokenReuseException();
        }

        // 3. Load current user and authorities from database
        CustomUserDetails userDetails =
                (CustomUserDetails) userDetailsService.loadUserByUsername(
                        result.refreshToken().getUser().getUsername()
                );

        // 4. Create Authentication for JWT generation
        Authentication authentication =
                new UsernamePasswordAuthenticationToken(
                        userDetails,
                        null,
                        userDetails.getAuthorities()
                );

        // 5. Generate new access token
        String newAccessToken =
                jwtService.generateAccessToken(authentication);

        Set<String> roles = userDetails.getAuthorities()
                .stream()
                .map(GrantedAuthority::getAuthority)
                .filter(authority -> authority.startsWith("ROLE_"))
                .collect(Collectors.toSet());

        // 6. Return both new tokens
        return new LoginResponse(
                newAccessToken,
                result.rawToken(),
                "Bearer",
                jwtService.getAccessTokenTtlSeconds(),
                refreshTokenService.getRefreshTokenTtlSeconds(),
                userDetails.getUsername(),
                roles
        );
    }


}
