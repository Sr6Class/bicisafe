package pe.edu.untels.bicisafe.gateway.config;

import java.util.Arrays;
import java.util.List;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.gateway.route.RouteLocator;
import org.springframework.cloud.gateway.route.builder.RouteLocatorBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.reactive.CorsWebFilter;
import org.springframework.web.cors.reactive.UrlBasedCorsConfigurationSource;

/** Prefix-based routes, CORS and the service URLs injected from the environment. */
@Configuration
public class ConfiguracionGateway {

    @Value("${app.servicios.usuarios}")
    private String urlUsuarios;

    @Value("${app.servicios.rutas}")
    private String urlRutas;

    @Value("${app.servicios.incidentes}")
    private String urlIncidentes;

    @Value("${app.servicios.alertas}")
    private String urlAlertas;

    @Value("${app.cors.allowed-origins}")
    private String origenes;

    @Bean
    public RouteLocator rutas(RouteLocatorBuilder constructor) {
        return constructor.routes()
                // La ruta específica de rutas guardadas va antes que /api/rutas/**.
                .route("alertas", r -> r.order(-1)
                        .path("/api/rutas/guardadas/**")
                        .filters(f -> f.dedupeResponseHeader("Access-Control-Allow-Origin Access-Control-Allow-Credentials", "RETAIN_UNIQUE"))
                        .uri(urlAlertas))
                .route("usuarios", r -> r
                        .path("/api/auth/**", "/api/usuarios/**")
                        .filters(f -> f.dedupeResponseHeader("Access-Control-Allow-Origin Access-Control-Allow-Credentials", "RETAIN_UNIQUE"))
                        .uri(urlUsuarios))
                .route("rutas", r -> r
                        .path("/api/lugares/**", "/api/rutas/**")
                        .filters(f -> f.dedupeResponseHeader("Access-Control-Allow-Origin Access-Control-Allow-Credentials", "RETAIN_UNIQUE"))
                        .uri(urlRutas))
                .route("incidentes", r -> r
                        .path("/api/incidentes/**", "/api/v1/admin/**")
                        .filters(f -> f.dedupeResponseHeader("Access-Control-Allow-Origin Access-Control-Allow-Credentials", "RETAIN_UNIQUE"))
                        .uri(urlIncidentes))
                .build();
    }

    @Bean
    public CorsWebFilter cors() {
        CorsConfiguration configuracion = new CorsConfiguration();
        configuracion.setAllowedOriginPatterns(Arrays.asList(origenes.split(",")));
        configuracion.setAllowedMethods(List.of("GET", "POST", "PUT", "DELETE", "OPTIONS"));
        configuracion.setAllowedHeaders(List.of("*"));
        configuracion.setAllowCredentials(true);
        UrlBasedCorsConfigurationSource fuente = new UrlBasedCorsConfigurationSource();
        fuente.registerCorsConfiguration("/**", configuracion);
        return new CorsWebFilter(fuente);
    }
}
