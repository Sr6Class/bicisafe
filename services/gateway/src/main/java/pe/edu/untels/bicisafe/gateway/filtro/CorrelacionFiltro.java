package pe.edu.untels.bicisafe.gateway.filtro;

import java.util.UUID;

import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;

import reactor.core.publisher.Mono;

/** Asegura un ID de correlación en cada petición y lo devuelve en la respuesta. */
@Component
public class CorrelacionFiltro implements GlobalFilter, Ordered {

    public static final String CABECERA = "X-Correlation-Id";

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        String id = exchange.getRequest().getHeaders().getFirst(CABECERA);
        if (id == null || id.isBlank()) {
            id = UUID.randomUUID().toString();
        }
        String correlacion = id;
        ServerWebExchange mutado = exchange.mutate()
                .request(exchange.getRequest().mutate().header(CABECERA, correlacion).build())
                .build();
        mutado.getResponse().getHeaders().add(CABECERA, correlacion);
        return chain.filter(mutado);
    }

    @Override
    public int getOrder() {
        return Ordered.HIGHEST_PRECEDENCE;
    }
}
