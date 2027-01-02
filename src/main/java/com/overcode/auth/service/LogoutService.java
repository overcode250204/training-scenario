package com.overcode.auth.service;

import com.overcode.entity.AppUser;
import com.overcode.entity.RefreshToken;
import com.overcode.exception.InvalidRefreshTokenException;
import com.overcode.repository.AppUserRepository;
import com.overcode.repository.RefreshTokenRepository;
import com.overcode.security.RefreshTokenService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;

@Service
@RequiredArgsConstructor
public class LogoutService {

    private final RefreshTokenService refreshTokenService;
    private final RefreshTokenRepository refreshTokenRepository;
    private final AppUserRepository appUserRepository;

    @Transactional
    public void logout(String rawRefreshToken, String authenticationUsername) {
        String tokenHash = refreshTokenService.hashToken(rawRefreshToken);

        RefreshToken refreshToken = refreshTokenRepository
                .findByTokenHashForUpdate(tokenHash)
                .orElseThrow(() ->
                        new InvalidRefreshTokenException("Invalid refresh token!")
                );

        if (!refreshToken.getUser().getUsername().equals(authenticationUsername)) {
            throw new InvalidRefreshTokenException("Invalid refresh token!");
        }
        refreshToken.revoke();
    }

    @Transactional
    public int logoutAll(String authenticationUsername) {
        AppUser user = appUserRepository
                .findByUsername(authenticationUsername)
                .orElseThrow(() ->
                        new UsernameNotFoundException("User not found!")
                );
        // Invalidate all existing access tokens
        user.incrementTokenVersion();

        // Ensure tokenVersion is flushed before bulk update
        appUserRepository.flush();

        return refreshTokenRepository.revokeAllByUserId(
                user.getId(),
                Instant.now()
        );

    }

}
