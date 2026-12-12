package pe.edu.untels.bicisafe.gateway.filtro;

import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Optional;

import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;

import io.jsonwebtoken.Claims;
import reactor.core.publisher.Mono;

/** Valida el Bearer token antes de enrutar y propaga la identidad a los servicios. */
@Component
public class JwtFiltro implements GlobalFilter, Ordered {

    private static final List<String> RUTAS_PUBLICAS = List.of(
            "/api/auth/", "/actuator/health", "/v3/api-docs", "/swagger-ui");

    private final JwtValidador validador;

    public JwtFiltro(JwtValidador validador) {
        this.validador = validador;
    }

    private boolean esLecturaPublica(ServerWebExchange exchange, String ruta) {
        if (exchange.getRequest().getMethod() != HttpMethod.GET) {
            return false;
        }
        return ruta.equals("/api/incidentes")
                || ruta.startsWith("/api/incidentes/activos")
                || ruta.startsWith("/api/lugares")
                || (ruta.startsWith("/api/rutas") && !ruta.startsWith("/api/rutas/guardadas"));
    }

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        String ruta = exchange.getRequest().getURI().getPath();
        if (RUTAS_PUBLICAS.stream().anyMatch(ruta::startsWith) || esLecturaPublica(exchange, ruta)) {
            return chain.filter(exchange);
        }

        String autorizacion = exchange.getRequest().getHeaders().getFirst(HttpHeaders.AUTHORIZATION);
        if (autorizacion == null || !autorizacion.startsWith("Bearer ")) {
            return responder(exchange, HttpStatus.UNAUTHORIZED,
                    "{\"mensaje\":\"Debes iniciar sesión para acceder a este recurso.\"}");
        }

        Optional<Claims> claims = validador.validar(autorizacion.substring("Bearer ".length()));
        if (claims.isEmpty()) {
            return responder(exchange, HttpStatus.UNAUTHORIZED,
                    "{\"mensaje\":\"Token inválido o expirado.\"}");
        }

        Claims datos = claims.get();
        String rol = String.valueOf(datos.get("role", String.class));
        if (ruta.startsWith("/api/v1/admin/") && !"ADMIN".equalsIgnoreCase(rol)) {
            return responder(exchange, HttpStatus.FORBIDDEN,
                    "{\"mensaje\":\"Acceso denegado: se requiere rol ADMIN.\"}");
        }

        ServerWebExchange mutado = exchange.mutate()
                .request(exchange.getRequest().mutate()
                        .header("X-Usuario-Id", datos.getSubject())
                        .header("X-Rol", rol)
                        .build())
                .build();
        return chain.filter(mutado);
    }

    private Mono<Void> responder(ServerWebExchange exchange, HttpStatus estado, String cuerpo) {
        var respuesta = exchange.getResponse();
        respuesta.setStatusCode(estado);
        respuesta.getHeaders().setContentType(MediaType.APPLICATION_JSON);
        byte[] bytes = cuerpo.getBytes(StandardCharsets.UTF_8);
        return respuesta.writeWith(Mono.just(respuesta.bufferFactory().wrap(bytes)));
    }

    @Override
    public int getOrder() {
        return Ordered.HIGHEST_PRECEDENCE + 20;
    }
}
