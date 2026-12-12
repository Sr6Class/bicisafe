package pe.edu.untels.bicisafe.gateway.filtro;

import java.util.Optional;

import javax.crypto.SecretKey;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtParser;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;

/**
 * Valida el JWT HS256 en el gateway usando el mismo secreto e issuer que el servicio
 * de usuarios, sin necesidad de depender del núcleo JPA.
 */
@Component
public class JwtValidador {

    private final JwtParser parser;

    public JwtValidador(
            @Value("${app.jwt.secret}") String secreto,
            @Value("${app.jwt.issuer:bicisafe}") String emisor) {
        SecretKey clave = Keys.hmacShaKeyFor(secreto.getBytes());
        this.parser = Jwts.parser().verifyWith(clave).requireIssuer(emisor).build();
    }

    public Optional<Claims> validar(String token) {
        try {
            return Optional.of(parser.parseSignedClaims(token).getPayload());
        } catch (RuntimeException excepcion) {
            return Optional.empty();
        }
    }
}
