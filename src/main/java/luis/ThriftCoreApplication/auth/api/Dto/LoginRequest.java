package luis.ThriftCoreApplication.auth.api.Dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Value;
import luis.ThriftCoreApplication.auth.internal.Model.User;

import java.io.Serializable;

/**
 * DTO for {@link User}
 */
@Value
public class LoginRequest implements Serializable {
    @NotBlank(message = "El nombre de usuario no puede estar vacío")
    String username;
    @NotBlank(message = "La contraseña no puede estar vacía")
    String password;
}