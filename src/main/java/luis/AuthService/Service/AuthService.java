package luis.AuthService.Service;

import lombok.RequiredArgsConstructor;
import luis.AuthService.Dto.LoginRequest;
import luis.AuthService.Dto.RegisterRequest;
import luis.AuthService.Model.Role;
import luis.AuthService.Model.User;
import luis.AuthService.Repository.RoleRepository;
import luis.AuthService.Repository.UserRepository;
import luis.AuthService.Security.JwtUtils; // CAMBIO: Usamos la nueva clase
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final AuthenticationManager authenticationManager;
    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtils jwtUtils; // CAMBIO: Inyectamos JwtUtils

    public String login(LoginRequest loginRequest) {
        // 1. El AuthenticationManager usa el UserDetailsService y BCrypt internamente
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        loginRequest.getUsername(),
                        loginRequest.getPassword()
                )
        );

        // 2. Establecemos la autenticación en el contexto de seguridad
        SecurityContextHolder.getContext().setAuthentication(authentication);

        // 3. Generamos el token usando la lógica de HS512 que corregimos
        return jwtUtils.generateJwtToken(authentication);
    }

    public void register(RegisterRequest regRequest) {
        if (userRepository.existsByUsername(regRequest.getUsername())) {
            throw new RuntimeException("Error: El nombre de usuario ya existe.");
        }

        User user = new User();
        user.setUsername(regRequest.getUsername());
        user.setEmail(regRequest.getEmail());

        // La contraseña se guarda con el hash de BCrypt
        user.setPassword(passwordEncoder.encode(regRequest.getPassword()));

        // Asignamos el rol por defecto
        Role userRole = roleRepository.findByName("ROLE_USER")
                .orElseThrow(() -> new RuntimeException("Error: El rol no fue encontrado en la DB."));

        user.getRoles().add(userRole);
        userRepository.save(user);
    }
}