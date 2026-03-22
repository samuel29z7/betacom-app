package betacom.items.controller;

import betacom.items.dto.LoginRequestDto;
import betacom.items.dto.LoginResponseDto;
import betacom.items.dto.RegisterRequestDto;
import betacom.items.dto.RegisterResponseDto;
import betacom.items.service.AuthService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    @PostMapping("/register")
    public ResponseEntity<RegisterResponseDto> register(RegisterRequestDto request) {
        RegisterResponseDto response = authService.register(request);

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PostMapping("/login")
    public ResponseEntity<LoginResponseDto> login(@RequestBody LoginRequestDto request) {
        if (request.login() == null || request.password() == null) {
            return ResponseEntity.badRequest().build();
        }

        LoginResponseDto response = authService.login(request);

        return ResponseEntity.ok(response);
    }
}
