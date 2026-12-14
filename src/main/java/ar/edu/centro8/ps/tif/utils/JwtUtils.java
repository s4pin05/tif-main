package ar.edu.centro8.ps.tif.utils;

import com.auth0.jwt.JWT;
import com.auth0.jwt.JWTVerifier;
import com.auth0.jwt.algorithms.Algorithm;
import com.auth0.jwt.exceptions.JWTVerificationException;
import com.auth0.jwt.interfaces.Claim;
import com.auth0.jwt.interfaces.DecodedJWT;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import java.util.Date;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

@Component
public class JwtUtils {

    private static final Logger log = LoggerFactory.getLogger(JwtUtils.class);

    private final String privateKey;
    private final String userGenerator;

    public JwtUtils(@Value("${security.jwt.private.key:}") String privateKey,
                    @Value("${security.jwt.user.generator:UNIVERSIDAD-SEC}") String userGenerator) {
        if (StringUtils.hasText(privateKey)) {
            this.privateKey = privateKey;
        } else {
            // Permite arrancar en local sin configurar secretos. En producción
            // siempre hay que definir PRIVATE_KEY para que los tokens sobrevivan
            // a los reinicios (y para que la firma sea realmente secreta).
            this.privateKey = UUID.randomUUID() + "-" + UUID.randomUUID();
            log.warn("PRIVATE_KEY no está definida: se generó una clave JWT aleatoria. "
                    + "Los tokens dejarán de ser válidos al reiniciar. Definí PRIVATE_KEY en producción.");
        }
        this.userGenerator = userGenerator;
    }

    /**
     * Genera un token JWT firmado a partir de la autenticación del usuario.
     */
    public String createToken(Authentication authentication) {
        Algorithm algorithm = Algorithm.HMAC256(this.privateKey);

        String username = authentication.getPrincipal().toString();

        String authorities = authentication.getAuthorities()
                .stream()
                .map(GrantedAuthority::getAuthority)
                .collect(Collectors.joining(","));

        return JWT.create()
                .withIssuer(this.userGenerator)
                .withSubject(username)
                .withClaim("authorities", authorities)
                .withIssuedAt(new Date())
                .withExpiresAt(new Date(System.currentTimeMillis() + 1800000)) // 30 minutos
                .withJWTId(UUID.randomUUID().toString())
                .withNotBefore(new Date(System.currentTimeMillis() - 1000)) // Tolerancia de 1 segundo
                .sign(algorithm);
    }

    /**
     * Valida y decodifica un token JWT.
     */
    public DecodedJWT validateToken(String token) {
        try {
            Algorithm algorithm = Algorithm.HMAC256(this.privateKey);
            JWTVerifier verifier = JWT.require(algorithm)
                    .withIssuer(this.userGenerator)
                    .build();

            return verifier.verify(token);
        } catch (JWTVerificationException exception) {
            throw new JWTVerificationException("Token invalido o expirado");
        }
    }

    public String extractUsername(DecodedJWT decodedJWT) {
        return decodedJWT.getSubject();
    }

    public Claim getSpecificClaim(DecodedJWT decodedJWT, String claimName) {
        return decodedJWT.getClaim(claimName);
    }

    public Map<String, Claim> returnAllClaims(DecodedJWT decodedJWT) {
        return decodedJWT.getClaims();
    }
}
