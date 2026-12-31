package com.overcode.auth.service;

import com.overcode.auth.dto.LoginRequest;
import com.overcode.auth.dto.LoginResponse;
import com.overcode.auth.dto.RegisterRequest;
import com.overcode.entity.AppUser;
import com.overcode.entity.Role;
import com.overcode.exception.DuplicateUserException;
import com.overcode.repository.AppUserRepository;
import com.overcode.repository.RoleRepository;
import com.overcode.security.CustomUserDetails;
import com.overcode.security.JwtService;
import com.overcode.security.RefreshTokenService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Locale;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final AppUserRepository appUserRepository;

    private final RoleRepository roleRepository;

    private final PasswordEncoder passwordEncoder;

    private final AuthenticationManager authenticationManager;

    private final JwtService jwtService;

    private final RefreshTokenService refreshTokenService;


    @Transactional
    public void register(RegisterRequest request) {
        String username = request.username()
                .trim().toLowerCase(Locale.ROOT);

        String email = request.email()
                .trim().toLowerCase(Locale.ROOT);

        if (appUserRepository.existsByUsername(username)) {
            throw new DuplicateUserException("Username already exists!");
        }

        if (appUserRepository.existsByEmail(email)) {
            throw new DuplicateUserException("Email already exists!");
        }

        Role userRole = roleRepository.findByName("ROLE_USER")
                .orElseThrow(() ->
                        new IllegalStateException("Default role ROLE_USER not found!"));

        String passwordHash = passwordEncoder.encode(request.password());
        AppUser user = new AppUser(
                username,
                email,
                passwordHash
        );
        user.addRole(userRole);
        appUserRepository.save(user);
    }

    public LoginResponse login(LoginRequest request) {
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        request.username(),
                        request.password()
                )
        );
        CustomUserDetails userDetails = (CustomUserDetails) authentication.getPrincipal();

        Set<String> roles = authentication.getAuthorities()
                .stream()
                .map(GrantedAuthority::getAuthority)
                .filter(authority -> authority.startsWith("ROLE_"))
                .collect(Collectors.toSet());


        AppUser user = appUserRepository.findByUsername(userDetails.getUsername())
                .orElseThrow(() -> new IllegalStateException("Authenticated user not found"));

        String accessToken = jwtService.generateAccessToken(authentication);

        String rawRefreshToken = refreshTokenService.generateRawToken();

        refreshTokenService.createRefreshToken(user, rawRefreshToken);

        return new LoginResponse(
                accessToken,
                rawRefreshToken,
                "Bearer",
                jwtService.getAccessTokenTtlSeconds(),
                refreshTokenService.getRefreshTokenTtlSeconds(),
                userDetails.getUsername(),
                roles
        );

    }

}
