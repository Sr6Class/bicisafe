package pe.edu.untels.bicisafe.incidentes.evento;

import java.util.Queue;
import java.util.concurrent.ConcurrentLinkedQueue;

import org.springframework.stereotype.Component;

/**
 * Publicador en memoria para la fase 1. La fase 2 sustituye esta implementación por
 * un outbox persistente + broker, sin cambiar el contrato {@link PublicadorEventos}.
 */
@Component
public class PublicadorEventosEnMemoria implements PublicadorEventos {

    private final Queue<EventoIncidente> eventos = new ConcurrentLinkedQueue<>();

    @Override
    public void publicar(EventoIncidente evento) {
        eventos.add(evento);
    }

    public Queue<EventoIncidente> eventosPendientes() {
        return eventos;
    }
}
