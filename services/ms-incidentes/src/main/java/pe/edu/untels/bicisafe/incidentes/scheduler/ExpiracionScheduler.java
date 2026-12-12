package pe.edu.untels.bicisafe.incidentes.scheduler;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.EnumSet;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import pe.edu.untels.bicisafe.incidentes.admin.service.ServicioParametros;
import pe.edu.untels.bicisafe.incidentes.domain.EstadoIncidente;
import pe.edu.untels.bicisafe.incidentes.domain.Incidente;
import pe.edu.untels.bicisafe.incidentes.repository.IncidenteRepository;

/**
 * HU-15: every minute, expires reports whose validity window has ended.
 *
 * <ul>
 *   <li>PENDIENTE / EN_DISPUTA: 2 hours after creation.</li>
 *   <li>CONFIRMADO: 6 hours after the last confirmation (each confirmation restarts it).</li>
 * </ul>
 *
 * <p>The thresholds are read from {@link ServicioParametros} on each run, so ADMIN
 * changes are applied without restarting. Finished (RESUELTO/INVALIDO/EXPIRADO)
 * incidents are never selected by the repository queries.
 */
@Component
public class ExpiracionScheduler {

    private static final Logger LOGGER = LoggerFactory.getLogger(ExpiracionScheduler.class);

    private static final EnumSet<EstadoIncidente> ESTADOS_VIGENTES = EnumSet.of(
            EstadoIncidente.PENDIENTE, EstadoIncidente.EN_DISPUTA, EstadoIncidente.CONFIRMADO);

    private final IncidenteRepository incidenteRepository;
    private final ServicioParametros parametros;

    public ExpiracionScheduler(IncidenteRepository incidenteRepository, ServicioParametros parametros) {
        this.incidenteRepository = incidenteRepository;
        this.parametros = parametros;
    }

    @Scheduled(fixedRate = 60_000, initialDelay = 60_000)
    @Transactional
    public void expirarIncidentesVencidos() {
        Instant ahora = Instant.now();
        Instant cortePendiente = ahora.minus(Math.max(1, parametros.horasSinConfirmar()), ChronoUnit.HOURS);
        Instant corteConfirmado = ahora.minus(Math.max(1, parametros.horasTrasConfirmacion()), ChronoUnit.HOURS);

        Map<UUID, Incidente> candidatos = new LinkedHashMap<>();
        for (Incidente incidente : incidenteRepository.findVencidosPorFecha(ESTADOS_VIGENTES, cortePendiente)) {
            candidatos.putIfAbsent(incidente.getId(), incidente);
        }
        for (Incidente incidente : incidenteRepository.findConfirmadosSinConfirmacionReciente(
                EstadoIncidente.CONFIRMADO, corteConfirmado)) {
            candidatos.putIfAbsent(incidente.getId(), incidente);
        }

        int expirados = 0;
        for (Incidente incidente : candidatos.values()) {
            if (incidente.getEstado() == EstadoIncidente.CONFIRMADO
                    && incidente.getFechaUltimaConfirmacion() != null
                    && incidente.getFechaUltimaConfirmacion().isAfter(corteConfirmado)) {
                continue;
            }
            incidente.marcarComoExpirado();
            incidenteRepository.save(incidente);
            expirados++;
        }
        if (expirados > 0) {
            LOGGER.info("Se expiraron {} incidentes por vencimiento de vigencia.", expirados);
        }
    }
}
