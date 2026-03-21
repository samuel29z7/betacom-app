package betacom.items.service;

import betacom.items.dto.RegisterRequestDto;
import betacom.items.dto.RegisterResponseDto;
import betacom.items.model.User;
import betacom.items.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Transactional
    public RegisterResponseDto register(RegisterRequestDto request) {

        validate(request);

        if (userRepository.existsByLogin(request.login())) {
            throw new IllegalStateException("Login already taken");
        }

        User user = User.builder()
            .login(request.login())
            .password(passwordEncoder.encode(request.password()))
            .build();

        User saved = userRepository.save(user);

        return RegisterResponseDto.builder()
            .id(saved.getId())
            .login(saved.getLogin())
            .createdAt(saved.getCreatedAt())
            .build();
    }

    private void validate(RegisterRequestDto request) {

        if (request.login() == null || request.login().length() < 3 || request.login().length() > 64) {
            throw new IllegalArgumentException("Login must be between 3 and 64 characters");
        }

        if (request.password() == null || request.password().length() < 8) {
            throw new IllegalArgumentException("Password must be at least 8 characters");
        }
    }
}
