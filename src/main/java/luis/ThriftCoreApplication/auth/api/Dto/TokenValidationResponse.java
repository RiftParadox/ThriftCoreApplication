package luis.ThriftCoreApplication.auth.api.Dto;


import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class TokenValidationResponse {
    private String username;
    private boolean isValid;
}
