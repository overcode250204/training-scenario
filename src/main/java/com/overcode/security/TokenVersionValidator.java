package com.overcode.security;

import com.overcode.entity.AppUser;
import com.overcode.repository.AppUserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.oauth2.core.OAuth2Error;
import org.springframework.security.oauth2.core.OAuth2TokenValidator;
import org.springframework.security.oauth2.core.OAuth2TokenValidatorResult;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class TokenVersionValidator implements OAuth2TokenValidator<Jwt> {

    private final AppUserRepository appUserRepository;

    @Override
    public OAuth2TokenValidatorResult validate(Jwt jwt) {
        Object tokenVersionClaim  = jwt.getClaims().get("tokenVersion");
        if (!(tokenVersionClaim instanceof Number number)) {
            return invalidToken();
        }
        long tokenVersion = number.longValue();

        AppUser user = appUserRepository.findByUsername(jwt.getSubject()).orElse(null);
        if (user == null) {
            return invalidToken();
        }

        if (user.getTokenVersion() != tokenVersion) {
            return invalidToken();
        }

        return OAuth2TokenValidatorResult.success();
    }

    private OAuth2TokenValidatorResult invalidToken() {
        OAuth2Error error = new OAuth2Error(
                "invalid_token",
                "Token version is invalid",
                null
        );

        return OAuth2TokenValidatorResult.failure(error);
    }

}
