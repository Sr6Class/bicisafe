package pe.edu.untels.bicisafe.incidentes.domain;

/**
 * Lifecycle status of an incident governed by community consensus.
 */
public enum EstadoIncidente {
    PENDIENTE,
    EN_DISPUTA,
    CONFIRMADO,
    INVALIDO,
    RESUELTO,
    EXPIRADO
}
