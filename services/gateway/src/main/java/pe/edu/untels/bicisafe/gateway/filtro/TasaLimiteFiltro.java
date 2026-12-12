package pe.edu.untels.bicisafe.gateway.filtro;

import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;
import java.util.concurrent.atomic.AtomicInteger;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;

import reactor.core.publisher.Mono;

/** Límite de peticiones en memoria por IP y minuto (sin depender de Redis). */
@Component
public class TasaLimiteFiltro implements GlobalFilter, Ordered {

    private record Ventana(long minuto, AtomicInteger peticiones) {
    }

    private final int maximo;
    private final ConcurrentMap<String, Ventana> contadores = new ConcurrentHashMap<>();

    public TasaLimiteFiltro(@Value("${app.rate-limit.max-peticiones:100}") int maximo) {
        this.maximo = Math.max(1, maximo);
    }

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        String ip = exchange.getRequest().getRemoteAddress() == null
                ? "desconocida"
                : exchange.getRequest().getRemoteAddress().getAddress().getHostAddress();
        long minuto = Instant.now().getEpochSecond() / 60;
        Ventana ventana = contadores.compute(ip, (clave, anterior) ->
                anterior != null && anterior.minuto() == minuto
                        ? anterior
                        : new Ventana(minuto, new AtomicInteger()));
        if (ventana.peticiones().incrementAndGet() > maximo) {
            var respuesta = exchange.getResponse();
            respuesta.setStatusCode(HttpStatus.TOO_MANY_REQUESTS);
            respuesta.getHeaders().setContentType(MediaType.APPLICATION_JSON);
            byte[] cuerpo = "{\"mensaje\":\"Demasiadas peticiones. Intenta en unos segundos.\"}"
                    .getBytes(StandardCharsets.UTF_8);
            return respuesta.writeWith(Mono.just(respuesta.bufferFactory().wrap(cuerpo)));
        }
        contadores.entrySet().removeIf(entrada -> entrada.getValue().minuto() < minuto);
        return chain.filter(exchange);
    }

    @Override
    public int getOrder() {
        return Ordered.HIGHEST_PRECEDENCE + 10;
    }
}
