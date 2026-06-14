package com.enset.codevault.security;

import com.enset.codevault.auth.entity.RefreshToken;
import com.enset.codevault.auth.repository.RefreshTokenRepository;
import com.enset.codevault.user.entity.User;
import com.enset.codevault.user.enums.Provider;
import com.enset.codevault.user.enums.Role;
import com.enset.codevault.user.repository.UserRepository;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.client.authentication.OAuth2AuthenticationToken;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.security.web.authentication.SimpleUrlAuthenticationSuccessHandler;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.util.UriComponentsBuilder;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;

/**
 * @author ELHAID Yousef
 **/
@Component
@RequiredArgsConstructor
public class OAuth2SuccessHandler extends SimpleUrlAuthenticationSuccessHandler {

    private final UserRepository userRepository;
    private final RefreshTokenRepository refreshTokenRepository;
    private final JwtService jwtService;

    @Value("${application.oauth2.redirect-uri}")
    private String redirectUri;

    @Value("${application.security.jwt.refresh-token-expiration}")
    private long refreshTokenExpiration;

    @Override
    @Transactional
    public void onAuthenticationSuccess(
            HttpServletRequest request,
            HttpServletResponse response,
            Authentication authentication
    ) throws IOException {

        OAuth2AuthenticationToken oauthToken = (OAuth2AuthenticationToken) authentication;
        OAuth2User oAuth2User = oauthToken.getPrincipal();
        String registrationId = oauthToken.getAuthorizedClientRegistrationId();

        String email = extractEmail(oAuth2User, registrationId);
        String providerId = extractProviderId(oAuth2User, registrationId);
        Provider provider = resolveProvider(registrationId);

        if (email == null || email.isBlank()) {
            getRedirectStrategy().sendRedirect(request, response,
                    redirectUri + "?error=email_not_found");
            return;
        }

        User user = findOrCreate(email, providerId, provider, oAuth2User);

        refreshTokenRepository.deleteAllByUser(user);

        String accessToken = jwtService.generateAccessToken(user.getEmail());

        RefreshToken refreshToken = RefreshToken.builder()
                .token(UUID.randomUUID().toString())
                .user(user)
                .expiresAt(LocalDateTime.now().plusSeconds(refreshTokenExpiration / 1000))
                .build();

        refreshTokenRepository.save(refreshToken);

        String targetUrl = UriComponentsBuilder.fromUriString(redirectUri)
                .queryParam("accessToken", accessToken)
                .queryParam("refreshToken", refreshToken.getToken())
                .build()
                .toUriString();

        getRedirectStrategy().sendRedirect(request, response, targetUrl);
    }

    private User findOrCreate(
            String email,
            String providerId,
            Provider provider,
            OAuth2User oAuth2User
    ) {
        // Returning OAuth2 user — most specific lookup
        Optional<User> byProvider = userRepository.findByProviderAndProviderId(provider, providerId);
        if (byProvider.isPresent()) {
            return byProvider.get();
        }

        // Existing LOCAL user logging in with OAuth2 for the first time
        Optional<User> byEmail = userRepository.findByEmail(email);
        if (byEmail.isPresent()) {
            User existing = byEmail.get();
            existing.setProviderId(providerId);
            return userRepository.save(existing);
        }

        // Brand new user — create from OAuth2 data
        return userRepository.save(User.builder()
                .email(email)
                .username(generateUniqueUsername(oAuth2User, provider))
                .password(null)
                .provider(provider)
                .providerId(providerId)
                .role(Role.USER)
                .active(true)
                .displayName(extractDisplayName(oAuth2User, provider))
                .avatarUrl(extractAvatarUrl(oAuth2User, provider))
                .build());
    }

    private String generateUniqueUsername(OAuth2User oAuth2User, Provider provider) {
        String base = switch (provider) {
            case GITHUB -> {
                String login = oAuth2User.getAttribute("login");
                yield login != null ? login : "user";
            }
            case GOOGLE -> {
                String email = oAuth2User.getAttribute("email");
                yield email != null ? email.split("@")[0] : "user";
            }
            default -> "user";
        };

        base = base.replaceAll("[^a-zA-Z0-9_]", "").toLowerCase();
        if (base.length() < 3) base = base + "user";

        String candidate = base;
        int suffix = 1;
        while (userRepository.existsByUsername(candidate)) {
            candidate = base + suffix++;
        }
        return candidate;
    }

    private String extractEmail(OAuth2User user, String registrationId) {
        return switch (registrationId) {
            case "github", "google" -> user.getAttribute("email");
            default -> null;
        };
    }

    private String extractProviderId(OAuth2User user, String registrationId) {
        return switch (registrationId) {
            case "github" -> {
                Object id = user.getAttribute("id");
                yield id != null ? String.valueOf(id) : null;
            }
            case "google" -> user.getAttribute("sub");
            default -> null;
        };
    }

    private Provider resolveProvider(String registrationId) {
        return switch (registrationId) {
            case "github" -> Provider.GITHUB;
            case "google" -> Provider.GOOGLE;
            default -> throw new IllegalArgumentException("Unsupported provider: " + registrationId);
        };
    }

    private String extractDisplayName(OAuth2User user, Provider provider) {
        return switch (provider) {
            case GITHUB, GOOGLE -> user.getAttribute("name");
            default -> null;
        };
    }

    private String extractAvatarUrl(OAuth2User user, Provider provider) {
        return switch (provider) {
            case GITHUB -> user.getAttribute("avatar_url");
            case GOOGLE -> user.getAttribute("picture");
            default -> null;
        };
    }
}