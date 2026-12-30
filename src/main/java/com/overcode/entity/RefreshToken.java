
package com.overcode.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.Objects;

@Entity
@Table(
        name = "refresh_tokens",
        uniqueConstraints = {
                @UniqueConstraint(
                        name = "uk_refresh_tokens_token_hash",
                        columnNames = "token_hash"
                )
        },
        indexes = {
                @Index(
                        name = "idx_refresh_tokens_user_id",
                        columnList = "user_id"
                ),
                @Index(
                        name = "idx_refresh_tokens_expires_at",
                        columnList = "expires_at"
                )
        }
)
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class RefreshToken {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private AppUser user;

    @NotBlank
    @Size(min = 64, max = 64)
    @Column(
            name = "token_hash",
            nullable = false,
            length = 64,
            updatable = false
    )
    private String tokenHash;

    @Column(name = "expires_at", nullable = false)
    private Instant expiresAt;

    @Column(name = "revoked_at")
    private Instant revokedAt;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "replaced_by_token_id")
    private RefreshToken replacedBy;

    public RefreshToken(
            AppUser user,
            String tokenHash,
            Instant expiresAt
    ) {
        this.user = Objects.requireNonNull(
                user,
                "User must not be null"
        );

        if (tokenHash == null || !tokenHash.matches("[0-9a-f]{64}")) {
            throw new IllegalArgumentException(
                    "Token hash must be a 64-character SHA-256 hex string"
            );
        }

        if (expiresAt == null || !expiresAt.isAfter(Instant.now())) {
            throw new IllegalArgumentException(
                    "Expiration time must be in the future"
            );
        }

        this.tokenHash = tokenHash;
        this.expiresAt = expiresAt;
    }

    public boolean isExpired() {
        return !expiresAt.isAfter(Instant.now());
    }

    public boolean isRevoked() {
        return revokedAt != null;
    }

    public boolean isActive() {
        return !isRevoked() && !isExpired();
    }

    public boolean isReplaced() {
        return replacedBy != null;
    }

    public void revoke() {
        if (revokedAt == null) {
            this.revokedAt = Instant.now();
        }
    }

    public void revokeAndReplaceWith(RefreshToken replacement) {
        Objects.requireNonNull(
                replacement,
                "Replacement token must not be null"
        );

        if (this == replacement) {
            throw new IllegalArgumentException(
                    "A token cannot replace itself"
            );
        }

        if (isRevoked()) {
            throw new IllegalStateException(
                    "Refresh token has already been revoked"
            );
        }

        if (isExpired()) {
            throw new IllegalStateException(
                    "Expired refresh token cannot be rotated"
            );
        }

        if (!Objects.equals(this.user.getId(), replacement.user.getId())) {
            throw new IllegalArgumentException(
                    "Replacement token must belong to the same user"
            );
        }

        this.replacedBy = replacement;
        revoke();
    }
    @PrePersist
    protected void onCreate() {
        this.createdAt = Instant.now();
    }
}
