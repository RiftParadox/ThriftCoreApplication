package luis.ThriftCoreApplication.auth.web.Controller;

import lombok.RequiredArgsConstructor;
import luis.ThriftCoreApplication.auth.internal.Service.AuthService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
public class AdminController {

    private final AuthService authService;

    // Endpoint para crear nuevos roles dinámicamente
    @PostMapping("/roles")
    public ResponseEntity<String> createRole(@RequestParam String name) {
        authService.createNewRole(name);
        return ResponseEntity.ok("Rol " + name + " creado exitosamente.");
    }

    // Endpoint para subir de nivel a un usuario
    @PutMapping("/promote")
    public ResponseEntity<String> promoteUser(@RequestParam String username, @RequestParam String role) {
        authService.assignRoleToUser(username, role);
        return ResponseEntity.ok("Usuario " + username + " ahora tiene el rol: " + role);
    }
}
