package luis.ThriftCoreApplication.auth.internal.Service;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import luis.ThriftCoreApplication.auth.api.Dto.LoginRequest;
import luis.ThriftCoreApplication.auth.api.Dto.RegisterRequest;
import luis.ThriftCoreApplication.auth.internal.Exception.ResourceNotFoundException;
import luis.ThriftCoreApplication.auth.internal.Exception.RoleAlreadyExistsException;
import luis.ThriftCoreApplication.auth.internal.Exception.UserAlreadyExistsException;
import luis.ThriftCoreApplication.auth.internal.Model.Role;
import luis.ThriftCoreApplication.auth.internal.Model.User;
import luis.ThriftCoreApplication.auth.internal.Repository.RoleRepository;
import luis.ThriftCoreApplication.auth.internal.Repository.UserRepository;
import luis.ThriftCoreApplication.auth.internal.Security.JwtUtils;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.HashSet;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final AuthenticationManager authenticationManager;
    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtils jwtUtils;

    public String login(LoginRequest loginRequest) {
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        loginRequest.getUsername(),
                        loginRequest.getPassword()
                )
        );

        SecurityContextHolder.getContext().setAuthentication(authentication);
        return jwtUtils.generateJwtToken(authentication);
    }

    public void register(RegisterRequest request) {
        // Validaciones funcionales (Elegantes y sin IFs pesados)
        userRepository.findByUsername(request.getUsername())
                .ifPresent(user -> { throw new UserAlreadyExistsException("El nombre de usuario ya está en uso"); });

        userRepository.findByEmail(request.getEmail())
                .ifPresent(user -> { throw new UserAlreadyExistsException("El correo electrónico ya está registrado"); });

        // Creación del usuario
        User user = new User();
        user.setUsername(request.getUsername());
        user.setEmail(request.getEmail());
        user.setPassword(passwordEncoder.encode(request.getPassword()));

        // ASIGNACIÓN DE ROL:
        // Buscamos el rol USER en la DB. Si no existe, podrías lanzar una excepción
        // o crearlo ahí mismo. Aquí asumimos que ya existe en tu tabla 'roles'.
        Role userRole = roleRepository.findByName("ROLE_USER")
                .orElseThrow(() -> new RuntimeException("Error: El rol ROLE_USER no existe en la base de datos."));

        user.setRoles(new HashSet<>(Collections.singletonList(userRole)));

        userRepository.save(user);
    }

    @Transactional
    public void assignRoleToUser(String username, String roleName) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("Usuario '" + username + "' no encontrado"));

        Role newRole = roleRepository.findByName("ROLE_" + roleName.toUpperCase())
                .orElseThrow(() -> new ResourceNotFoundException("El rol " + roleName + " no existe."));

        user.getRoles().add(newRole);
        userRepository.save(user);
    }

    public void createNewRole(String roleName) {
        String formattedName = "ROLE_" + roleName.toUpperCase();

        roleRepository.findByName(formattedName)
                .ifPresent(r -> { throw new RoleAlreadyExistsException("El rol " + roleName + " ya está registrado."); });

        Role role = new Role();
        role.setName(formattedName);
        roleRepository.save(role);
    }
}