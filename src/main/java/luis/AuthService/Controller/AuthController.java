package luis.AuthService.Controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import luis.AuthService.Dto.JwtResponse;
import luis.AuthService.Dto.LoginRequest;
import luis.AuthService.Dto.RegisterRequest;
import luis.AuthService.Service.AuthService;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
@Validated
public class AuthController {
    private final AuthService authService;

    @PostMapping("/register")
    public ResponseEntity<String> register(@Valid @RequestBody RegisterRequest registerRequest) {
        authService.register(registerRequest);
        return ResponseEntity.ok("Usuario registrado exitosamente. Ya puedes iniciar sesión.");
    }

    @PostMapping("/login")
    public ResponseEntity<JwtResponse> login(@Valid @RequestBody LoginRequest loginRequest) {
        String token = authService.login(loginRequest);
        return ResponseEntity.ok(new JwtResponse(token, loginRequest.getUsername()));
    }
}
