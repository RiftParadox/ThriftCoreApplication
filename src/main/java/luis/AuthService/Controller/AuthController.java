package luis.AuthService.Controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import luis.AuthService.Dto.JwtResponse;
import luis.AuthService.Dto.LoginRequest;
import luis.AuthService.Dto.RegisterRequest;
import luis.AuthService.Dto.TokenValidationResponse; // Importamos el nuevo DTO
import luis.AuthService.Service.AuthService;
import luis.AuthService.Security.JwtUtils; // Necesitamos importar JwtUtils
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.Optional;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
@Validated
public class AuthController {

    private final AuthService authService;
    private final JwtUtils jwtUtils; // SOLUCIÓN 1: Inyectamos JwtUtils aquí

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

    @GetMapping("/validate")
    public ResponseEntity<TokenValidationResponse> validateToken(@RequestParam("token") String token) {
        return Optional.of(token)
                .filter(jwtUtils::validateJwtToken)
                .map(t -> ResponseEntity.ok(
                        new TokenValidationResponse(jwtUtils.getUserNameFromJwtToken(t), true)))
                .orElseGet(() -> ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                        .body(new TokenValidationResponse(null, false)));
    }

    @GetMapping("/profile")
    public String userProfile() {
        return "Si puedes leer esto, tu filtro JWT funciona perfectamente.";
    }
}