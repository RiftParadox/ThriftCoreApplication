package luis.ThriftCoreApplication.auth.api.Dto;

import lombok.Value;

import java.io.Serializable;

@Value
public class JwtResponse implements Serializable {
    String token;
    String type = "Bearer"; // Estándar para JWT
    String username;

    public JwtResponse(String accessToken, String username) {
        this.token = accessToken;
        this.username = username;
    }
}
