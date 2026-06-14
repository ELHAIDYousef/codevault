package com.enset.codevault.auth.controller;

import com.enset.codevault.auth.dto.AuthResponse;
import com.enset.codevault.auth.dto.LoginRequest;
import com.enset.codevault.auth.dto.RefreshTokenRequest;
import com.enset.codevault.auth.dto.RegisterRequest;
import com.enset.codevault.auth.service.AuthService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * @author ELHAID Yousef
 **/
@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    public AuthResponse register(@Valid @RequestBody RegisterRequest request) {
        return authService.register(request);
    }

    @PostMapping("/login")
    public AuthResponse login(@Valid @RequestBody LoginRequest request) {
        return authService.login(request);
    }

    @PostMapping("/refresh")
    public AuthResponse refresh(@Valid @RequestBody RefreshTokenRequest request) {
        return authService.refresh(request.getRefreshToken());
    }

    @PostMapping("/logout")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void logout(@Valid @RequestBody RefreshTokenRequest request) {
        authService.logout(request.getRefreshToken());
    }

    @GetMapping("/oauth2/token")
    public ResponseEntity<?> getOAuth2Token(
            @RequestParam(required = false) String accessToken,
            @RequestParam(required = false) String refreshToken,
            @RequestParam(required = false) String error) {

        if (error != null) {
            return ResponseEntity.badRequest()
                    .body(new com.enset.codevault.exception.ErrorResponse(
                            "OAuth2 login failed: " + error, 400));
        }

        if (accessToken == null || refreshToken == null) {
            return ResponseEntity.badRequest()
                    .body(new com.enset.codevault.exception.ErrorResponse(
                            "Missing tokens", 400));
        }

        return ResponseEntity.ok(AuthResponse.builder()
                .accessToken(accessToken)
                .refreshToken(refreshToken)
                .build());
    }
}