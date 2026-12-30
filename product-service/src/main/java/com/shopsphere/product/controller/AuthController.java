package com.shopsphere.product.controller;
import com.shopsphere.product.dto.RegisterRequest;
import com.shopsphere.product.dto.RegisterResponse;
import com.shopsphere.product.service.UserService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import com.shopsphere.product.dto.LoginRequest;
import com.shopsphere.product.dto.LoginResponse;
import com.shopsphere.product.dto.RefreshRequest;
import com.shopsphere.product.dto.RefreshResponse;
import com.shopsphere.product.service.JwtService;
import com.shopsphere.product.service.CustomUserDetailsService;
import com.shopsphere.product.service.RefreshTokenService;
import org.springframework.web.server.ResponseStatusException;
import com.shopsphere.product.repository.UserRepository;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final UserService userService;
    private final RefreshTokenService refreshTokenService;
    private final JwtService jwtService;
    private final CustomUserDetailsService userDetailsService;
    private final UserRepository userRepository;
    public AuthController(UserService userService,
                          RefreshTokenService refreshTokenService,
                          JwtService jwtService,
                          CustomUserDetailsService userDetailsService,
                          UserRepository userRepository) {
        this.userService = userService;
        this.refreshTokenService = refreshTokenService;
        this.jwtService = jwtService;
        this.userDetailsService = userDetailsService;
        this.userRepository = userRepository;
    }

    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    public RegisterResponse register(
            @Valid @RequestBody RegisterRequest request) {
        return userService.register(request);
    }

    @PostMapping("/login")
    public LoginResponse login(
            @Valid @RequestBody LoginRequest request) {

        return userService.login(request);
    }

    @PostMapping("/refresh")
    public RefreshResponse refresh(
            @Valid @RequestBody RefreshRequest request) {

        // 1. Rotate the refresh token
        RefreshTokenService.RotatedToken rotatedToken =
                refreshTokenService.rotateRefreshToken(
                        request.refreshToken()
                );

        // 2. Load the user associated with the refresh token
        var userDetails = userDetailsService.loadUserByUsername(
                userRepository.findById(rotatedToken.userId())
                        .orElseThrow(() -> new ResponseStatusException(
                                HttpStatus.UNAUTHORIZED,
                                "User not found"
                        )).getEmail()
        );

        // 3. Generate a new access token
        String accessToken = jwtService.generateToken(
                userDetails,
                rotatedToken.userId()
        );

        // 4. Return both new tokens
        return new RefreshResponse(
                "Token refreshed successfully",
                "Bearer",
                accessToken,
                rotatedToken.refreshToken(),
                jwtService.getExpirationSeconds()
        );
    }


}

