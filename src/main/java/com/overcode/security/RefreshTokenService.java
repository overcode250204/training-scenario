package com.overcode.security;

import com.overcode.entity.AppUser;
import com.overcode.entity.RefreshToken;
import com.overcode.exception.InvalidRefreshTokenException;
import com.overcode.repository.RefreshTokenRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.Duration;
import java.time.Instant;
import java.util.Base64;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class RefreshTokenService {

    private static final int TOKEN_BYTE_LENGTH = 64;

    private final RefreshTokenRepository refreshTokenRepository;


    private final SecureRandom secureRandom;

    @Value("${app.security.jwt.refresh-token-ttl}")
    private Duration refreshTokenTtl;


    public String generateRawToken() {
        byte[] randomBytes = new byte[TOKEN_BYTE_LENGTH];
        secureRandom.nextBytes(randomBytes);
        return Base64.getUrlEncoder()
                .withoutPadding()
                .encodeToString(randomBytes);
    }

    public String hashToken(String rawToken) {
        try {
            MessageDigest digest =
                    MessageDigest.getInstance("SHA-256");

            byte[] hash = digest.digest(
                    rawToken.getBytes(StandardCharsets.UTF_8)
            );

            return java.util.HexFormat.of().formatHex(hash);

        } catch (NoSuchAlgorithmException exception) {
            throw new IllegalStateException(
                    "SHA-256 algorithm is not available",
                    exception
            );
        }
    }

    @Transactional
    public RefreshToken createRefreshToken(
            AppUser user,
            String rawToken
    ) {
        String tokenHash = hashToken(rawToken);

        UUID familyId = UUID.randomUUID();

        RefreshToken refreshToken = new RefreshToken(
                user,
                tokenHash,
                Instant.now().plus(refreshTokenTtl),
                familyId
        );
        return refreshTokenRepository.save(refreshToken);
    }


    @Transactional
    public RotationResult rotateToken(String oldRawToken) {

        String oldTokenHash = hashToken(oldRawToken);

        RefreshToken oldToken = refreshTokenRepository
                .findByTokenHashForUpdate(oldTokenHash)
                .orElseThrow(() ->
                        new InvalidRefreshTokenException(
                                "Invalid refresh token"
                        )
                );

        // Detect reuse
        if (oldToken.isRevoked()) {

            refreshTokenRepository.revokeAllByFamilyId(
                    oldToken.getFamilyId(), Instant.now()

            );

            return RotationResult.detectedReuse();
        }

        if (oldToken.isExpired()) {
            throw new InvalidRefreshTokenException(
                    "Refresh token has expired"
            );
        }

        String newRawToken = generateRawToken();

        RefreshToken newToken = new RefreshToken(
                oldToken.getUser(),
                hashToken(newRawToken),
                Instant.now().plus(refreshTokenTtl),
                oldToken.getFamilyId()
        );

        refreshTokenRepository.save(newToken);

        oldToken.revokeAndReplaceWith(newToken);

        return RotationResult.success(newRawToken, newToken);
    }

    public long getRefreshTokenTtlSeconds() {
        return refreshTokenTtl.toSeconds();
    }

    public record RotationResult(
            String rawToken,
            RefreshToken refreshToken,
            boolean reuseDetected
    ) {
        public static RotationResult success(
                String rawToken,
                RefreshToken refreshToken
        ) {
            return new RotationResult(rawToken, refreshToken, false);
        }

        public static RotationResult detectedReuse() {
            return new RotationResult(null, null, true);
        }
    }
}


