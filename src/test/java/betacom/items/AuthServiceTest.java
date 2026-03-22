package betacom.items;

import betacom.items.dto.RegisterRequestDto;
import betacom.items.dto.RegisterResponseDto;
import betacom.items.model.User;
import betacom.items.repository.UserRepository;
import betacom.items.service.AuthService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.Instant;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private AuthService authService;

    @Test
    @DisplayName("Should register a new user successfully")
    void shouldRegisterUserSuccessfully() {
        // given
        RegisterRequestDto request = new RegisterRequestDto("testUser", "password123");

        when(userRepository.existsByLogin("testUser")).thenReturn(false);
        when(passwordEncoder.encode("password123")).thenReturn("hashedPassword");

        User savedUser = new User();
        savedUser.setId(UUID.randomUUID());
        savedUser.setLogin("testUser");
        savedUser.setPassword("hashedPassword");
        savedUser.setCreatedAt(Instant.now());

        when(userRepository.save(any(User.class))).thenReturn(savedUser);

        // when
        RegisterResponseDto response = authService.register(request);

        // then
        assertEquals("testUser", response.login());
        assertNotNull(response.id());
        verify(userRepository).save(any(User.class));
        verify(passwordEncoder).encode("password123");
    }

    @Test
    @DisplayName("Should throw IllegalStateException when login already exists")
    void shouldThrowExceptionWhenLoginExists() {
        // given
        RegisterRequestDto request = new RegisterRequestDto("testUser", "password123");

        when(userRepository.existsByLogin("testUser")).thenReturn(true);

        // when + then
        assertThrows(IllegalStateException.class, () -> authService.register(request));
    }

    @Test
    @DisplayName("Should throw IllegalArgumentException when password is too short")
    void shouldThrowExceptionWhenPasswordTooShort() {
        // given
        RegisterRequestDto request = new RegisterRequestDto("testUser", "123");

        // when + then
        assertThrows(IllegalArgumentException.class, () -> authService.register(request));
    }
}
