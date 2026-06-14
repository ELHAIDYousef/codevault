package com.enset.codevault.auth.service;

import com.enset.codevault.auth.dto.RegisterRequest;
import com.enset.codevault.auth.repository.RefreshTokenRepository;
import com.enset.codevault.exception.EmailAlreadyExistsException;
import com.enset.codevault.exception.UsernameAlreadyExistsException;
import com.enset.codevault.security.JwtService;
import com.enset.codevault.user.entity.User;
import com.enset.codevault.user.enums.Provider;
import com.enset.codevault.user.enums.Role;
import com.enset.codevault.user.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.util.ReflectionTestUtils;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * @author ELHAID Yousef
 **/
@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock UserRepository userRepository;
    @Mock RefreshTokenRepository refreshTokenRepository;
    @Mock PasswordEncoder passwordEncoder;
    @Mock JwtService jwtService;
    @Mock AuthenticationManager authenticationManager;

    @InjectMocks AuthService authService;

    @BeforeEach
    void setUp() {
        ReflectionTestUtils.setField(authService, "refreshTokenExpiration", 604800000L);
    }

    @Test
    void register_throwsEmailAlreadyExists_whenEmailTaken() {
        RegisterRequest request = buildRequest("taken@test.com", "newuser", "pass");
        when(userRepository.existsByEmail("taken@test.com")).thenReturn(true);

        assertThrows(EmailAlreadyExistsException.class,
                () -> authService.register(request));

        verify(userRepository, never()).save(any());
    }

    @Test
    void register_throwsUsernameAlreadyExists_whenUsernameTaken() {
        RegisterRequest request = buildRequest("new@test.com", "taken", "pass");
        when(userRepository.existsByEmail("new@test.com")).thenReturn(false);
        when(userRepository.existsByUsername("taken")).thenReturn(true);

        assertThrows(UsernameAlreadyExistsException.class,
                () -> authService.register(request));
    }

    @Test
    void register_encodesPassword_andSetsCorrectRole() {
        RegisterRequest request = buildRequest("new@test.com", "newuser", "rawpassword");

        when(userRepository.existsByEmail("new@test.com")).thenReturn(false);
        when(userRepository.existsByUsername("newuser")).thenReturn(false);
        when(passwordEncoder.encode("rawpassword")).thenReturn("hashedpassword");
        when(jwtService.generateAccessToken("new@test.com")).thenReturn("token");

        User savedUser = User.builder().id(1L).email("new@test.com").build();
        when(userRepository.save(any(User.class))).thenReturn(savedUser);
        when(refreshTokenRepository.save(any())).thenReturn(null);

        authService.register(request);

        ArgumentCaptor<User> captor = ArgumentCaptor.forClass(User.class);
        verify(userRepository).save(captor.capture());

        User captured = captor.getValue();
        assertThat(captured.getPassword()).isEqualTo("hashedpassword");
        assertThat(captured.getRole()).isEqualTo(Role.USER);
        assertThat(captured.getProvider()).isEqualTo(Provider.LOCAL);
        assertThat(captured.isActive()).isTrue();
    }

    private RegisterRequest buildRequest(String email, String username, String password) {
        RegisterRequest r = new RegisterRequest();
        r.setEmail(email);
        r.setUsername(username);
        r.setPassword(password);
        return r;
    }
}