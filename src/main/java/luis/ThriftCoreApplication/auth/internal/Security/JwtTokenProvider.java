package luis.ThriftCoreApplication.auth.internal.Security;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Component;

import java.util.Date;

@Component
public class JwtTokenProvider {

    // En producción, esto debe ir en application.properties y ser muy largo
    private String jwtSecret = "TuClaveSecretaSuperSeguraParaThriftIt2026";
    private long jwtExpirationInMs = 86400000; // 24 horas

    public String generateToken(Authentication authentication) {
        String username = authentication.getName();
        Date now = new Date();
        Date expiryDate = new Date(now.getTime() + jwtExpirationInMs);

        return Jwts.builder()
                .setSubject(username)
                .setIssuedAt(new Date())
                .setExpiration(expiryDate)
                .signWith(SignatureAlgorithm.HS512, jwtSecret)
                .compact();
    }

    // Aquí también irán métodos para validar el token y obtener el username del mismo
}
