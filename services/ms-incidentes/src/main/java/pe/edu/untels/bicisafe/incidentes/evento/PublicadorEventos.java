package pe.edu.untels.bicisafe.incidentes.evento;

/** Contrato del publicador de eventos de dominio (fase 2: outbox + broker). */
public interface PublicadorEventos {

    void publicar(EventoIncidente evento);
}
