package pe.edu.untels.bicisafe.gateway.filtro;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Date;
import java.util.UUID;

import javax.crypto.SecretKey;

import org.junit.jupiter.api.Test;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;

import static org.assertj.core.api.Assertions.assertThat;

class JwtValidadorTest {

    private static final String SECRETO = "bicisafe-test-secret-largo-de-al-menos-32-bytes";

    @Test
    void validaUnTokenFirmadoConElMismoSecreto() {
        JwtValidador validador = new JwtValidador(SECRETO, "bicisafe");
        SecretKey clave = Keys.hmacShaKeyFor(SECRETO.getBytes());
        String token = Jwts.builder()
                .subject(UUID.randomUUID().toString())
                .claim("role", "ADMIN")
                .issuer("bicisafe")
                .issuedAt(Date.from(Instant.now()))
                .expiration(Date.from(Instant.now().plus(1, ChronoUnit.HOURS)))
                .signWith(clave)
                .compact();

        assertThat(validador.validar(token)).isPresent();
        assertThat(validador.validar("token-invalido")).isEmpty();
    }
}
