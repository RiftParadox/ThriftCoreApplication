package luis.ThriftCoreApplication.auth.internal.Exception;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;

@RestControllerAdvice
public class GlobalExceptionHandler {

    // 1. Manejo de Credenciales Incorrectas (Login)
    @ExceptionHandler(BadCredentialsException.class)
    public ResponseEntity<Object> handleBadCredentials(BadCredentialsException ex) {
        return buildResponse(HttpStatus.UNAUTHORIZED, "Unauthorized", "Usuario o contraseña incorrectos");
    }

    // 2. Manejo de Validaciones del DTO (RegisterRequest)
    // Este captura los mensajes de @Email, @Size, etc.
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Object> handleValidationExceptions(MethodArgumentNotValidException ex) {
        Map<String, String> errors = new HashMap<>();
        ex.getBindingResult().getAllErrors().forEach((error) -> {
            String fieldName = ((FieldError) error).getField();
            String errorMessage = error.getDefaultMessage();
            errors.put(fieldName, errorMessage);
        });

        Map<String, Object> body = new LinkedHashMap<>();
        body.put("timestamp", LocalDateTime.now());
        body.put("status", HttpStatus.BAD_REQUEST.value());
        body.put("errors", errors); // Mandamos el mapa de errores detallado

        return new ResponseEntity<>(body, HttpStatus.BAD_REQUEST);
    }

    // 3. Manejo de Excepciones de Negocio (Tus excepciones personalizadas)
    // Captura UserAlreadyExistsException, ResourceNotFoundException, etc.
    @ExceptionHandler({UserAlreadyExistsException.class, ResourceNotFoundException.class, RoleAlreadyExistsException.class})
    public ResponseEntity<Object> handleBusinessExceptions(RuntimeException ex) {
        HttpStatus status = (ex instanceof ResourceNotFoundException) ? HttpStatus.NOT_FOUND : HttpStatus.CONFLICT;
        return buildResponse(status, status.getReasonPhrase(), ex.getMessage());
    }

    // 4. Manejo de Parámetros Faltantes (Para el /validate?token=)
    @ExceptionHandler(MissingServletRequestParameterException.class)
    public ResponseEntity<Object> handleMissingParams(MissingServletRequestParameterException ex) {
        return buildResponse(HttpStatus.BAD_REQUEST, "Bad Request", "El parámetro '" + ex.getParameterName() + "' es obligatorio.");
    }

    // 5. Manejo de Acceso Denegado (Seguridad Admin)
    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<Object> handleAccessDenied(AccessDeniedException ex) {
        return buildResponse(HttpStatus.FORBIDDEN, "Forbidden", "No tienes permisos para realizar esta acción.");
    }

    // 6. Error General del Servidor
    @ExceptionHandler(Exception.class)
    public ResponseEntity<Object> handleGeneralException(Exception ex) {
        return buildResponse(HttpStatus.INTERNAL_SERVER_ERROR, "Internal Server Error", "Ocurrió un error inesperado");
    }

    // Método utilitario para no repetir código (DRY)
    private ResponseEntity<Object> buildResponse(HttpStatus status, String error, String message) {
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("timestamp", LocalDateTime.now());
        body.put("status", status.value());
        body.put("error", error);
        body.put("message", message);
        return new ResponseEntity<>(body, status);
    }
}