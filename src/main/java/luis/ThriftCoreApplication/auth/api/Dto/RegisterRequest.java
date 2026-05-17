package luis.ThriftCoreApplication.auth.api.Dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Value;
import luis.ThriftCoreApplication.auth.internal.Model.User;

import java.io.Serializable;

/**
 * DTO for {@link User}
 */
@Value
public class RegisterRequest implements Serializable {
    @Size(message = "El usuario debe tener entre 3 y 20 caracteres", min = 3, max = 20)
    @NotBlank(message = "El nombre de usuario es obligatorio")
    String username;
    @Size(message = "La contraseña debe tener al menos 6 caracteres", min = 6)
    @NotBlank(message = "La contraseña es obligatoria")
    String password;
    @Email(message = "Debe ser un correo electrónico válido")
    @NotBlank(message = "El email es obligatorio")
    String email;
}