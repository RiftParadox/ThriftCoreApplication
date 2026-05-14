package luis.AuthService.Dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Value;

import java.io.Serializable;

/**
 * DTO for {@link luis.AuthService.Model.User}
 */
@Value
public class LoginRequest implements Serializable {
    @NotBlank(message = "El nombre de usuario no puede estar vacío")
    String username;
    @NotBlank(message = "La contraseña no puede estar vacía")
    String password;
}