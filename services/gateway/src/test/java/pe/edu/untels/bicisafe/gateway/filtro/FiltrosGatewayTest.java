package pe.edu.untels.bicisafe.gateway.filtro;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Date;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicReference;

import javax.crypto.SecretKey;

import org.junit.jupiter.api.Test;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.mock.http.server.reactive.MockServerHttpRequest;
import org.springframework.mock.web.server.MockServerWebExchange;
import org.springframework.web.server.ServerWebExchange;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import reactor.core.publisher.Mono;

import static org.assertj.core.api.Assertions.assertThat;

/** Pruebas de los filtros globales: correlación, JWT y límite de peticiones. */
class FiltrosGatewayTest {

    private static final String SECRETO = "bicisafe-test-secret-largo-de-al-menos-32-bytes";

    private static String tokenValido() {
        SecretKey clave = Keys.hmacShaKeyFor(SECRETO.getBytes());
        return Jwts.builder()
                .subject(UUID.randomUUID().toString())
                .claim("role", "CICLISTA")
                .issuer("bicisafe")
                .issuedAt(Date.from(Instant.now()))
                .expiration(Date.from(Instant.now().plus(1, ChronoUnit.HOURS)))
                .signWith(clave)
                .compact();
    }

    private static MockServerWebExchange exchange(String ruta) {
        return MockServerWebExchange.from(MockServerHttpRequest.get(ruta).build());
    }

    @Test
    void correlacionGeneraUnIdYCreaLaCabeceraEnLaRespuesta() {
        AtomicReference<ServerWebExchange> pasado = new AtomicReference<>();
        GatewayFilterChain cadena = e -> { pasado.set(e); return Mono.empty(); };
        MockServerWebExchange exchange = exchange("/api/incidentes/activos");

        new CorrelacionFiltro().filter(exchange, cadena).block();

        assertThat(pasado.get().getRequest().getHeaders().getFirst(CorrelacionFiltro.CABECERA)).isNotBlank();
        assertThat(exchange.getResponse().getHeaders().getFirst(CorrelacionFiltro.CABECERA)).isNotBlank();
    }

    @Test
    void jwtRechazaPeticionesSinTokenYPermiteLasRutasPublicas() {
        JwtFiltro filtro = new JwtFiltro(new JwtValidador(SECRETO, "bicisafe"));

        MockServerWebExchange protegida = exchange("/api/usuarios/perfil");
        filtro.filter(protegida, e -> Mono.empty()).block();
        assertThat(protegida.getResponse().getStatusCode()).isEqualTo(HttpStatus.UNAUTHORIZED);

        AtomicReference<ServerWebExchange> pasado = new AtomicReference<>();
        filtro.filter(exchange("/api/auth/login"), e -> { pasado.set(e); return Mono.empty(); }).block();
        assertThat(pasado.get()).isNotNull();

        AtomicReference<ServerWebExchange> mapaPublico = new AtomicReference<>();
        filtro.filter(exchange("/api/incidentes/activos"), e -> { mapaPublico.set(e); return Mono.empty(); }).block();
        assertThat(mapaPublico.get()).isNotNull();
    }

    @Test
    void jwtRechazaAccesoAdminParaRolCiclistaCon403() {
        JwtFiltro filtro = new JwtFiltro(new JwtValidador(SECRETO, "bicisafe"));
        MockServerWebExchange adminReq = MockServerWebExchange.from(MockServerHttpRequest
                .get("/api/v1/admin/parametros")
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + tokenValido())
                .build());

        filtro.filter(adminReq, e -> Mono.empty()).block();

        assertThat(adminReq.getResponse().getStatusCode()).isEqualTo(HttpStatus.FORBIDDEN);
    }

    @Test
    void jwtValidoPropagaLaIdentidadAlServicio() {
        AtomicReference<ServerWebExchange> pasado = new AtomicReference<>();
        MockServerWebExchange exchange = MockServerWebExchange.from(MockServerHttpRequest
                .get("/api/usuarios/perfil")
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + tokenValido())
                .build());

        new JwtFiltro(new JwtValidador(SECRETO, "bicisafe"))
                .filter(exchange, e -> { pasado.set(e); return Mono.empty(); })
                .block();

        assertThat(pasado.get().getRequest().getHeaders().getFirst("X-Rol")).isEqualTo("CICLISTA");
    }

    @Test
    void limiteDePeticionesDevuelve429AlSuperarElTope() {
        TasaLimiteFiltro filtro = new TasaLimiteFiltro(1);
        GatewayFilterChain cadena = e -> Mono.empty();

        filtro.filter(exchange("/api/incidentes/activos"), cadena).block();
        MockServerWebExchange segunda = exchange("/api/incidentes/activos");
        filtro.filter(segunda, cadena).block();

        assertThat(segunda.getResponse().getStatusCode()).isEqualTo(HttpStatus.TOO_MANY_REQUESTS);
    }
}
