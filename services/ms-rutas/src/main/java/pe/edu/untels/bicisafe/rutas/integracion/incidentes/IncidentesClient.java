package pe.edu.untels.bicisafe.rutas.integracion.incidentes;

import java.time.Duration;
import java.util.List;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

/**
 * Cliente hacia ms-incidentes para consultar incidencias sobre una ruta.
 *
 * <p>Fase 1: timeout explícito y sustituible por circuit breaker en fase 2.
 */
@Component
public class IncidentesClient {

    private final RestClient cliente;

    public IncidentesClient(
            RestClient.Builder constructor,
            @Value("${app.servicios.incidentes:http://localhost:8083}") String urlBase,
            @Value("${app.ors.timeout-segundos:5}") long timeoutSegundos) {
        SimpleClientHttpRequestFactory fabrica = new SimpleClientHttpRequestFactory();
        Duration espera = Duration.ofSeconds(Math.max(1, timeoutSegundos));
        fabrica.setConnectTimeout(espera);
        fabrica.setReadTimeout(espera);
        this.cliente = constructor.baseUrl(urlBase).requestFactory(fabrica).build();
    }

    /** Devuelve el JSON de incidentes activos a menos de 150 m del trazado. */
    public String incidentesEnRuta(List<double[]> puntos) {
        return cliente.post()
                .uri("/api/incidentes/en-ruta?radioMetros=150")
                .body(puntos)
                .retrieve()
                .body(String.class);
    }
}
