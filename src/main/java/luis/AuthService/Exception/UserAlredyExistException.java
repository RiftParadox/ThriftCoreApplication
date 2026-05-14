package luis.AuthService.Exception;

// Hereda de RuntimeException para que Spring pueda manejarla sin obligarte a usar throws en los métodos
public class UserAlreadyExistsException extends RuntimeException {
    public UserAlreadyExistsException(String message) {
        super(message);
    }
}