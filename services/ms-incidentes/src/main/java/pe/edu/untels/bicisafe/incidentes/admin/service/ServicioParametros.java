package pe.edu.untels.bicisafe.incidentes.admin.service;

/**
 * Hot-reloadable community parameters used by the business modules.
 *
 * <p>Values are read from {@code parametro_comunitario} on every call, so an ADMIN
 * change applies immediately without restarting the application. Implementations
 * fall back to the documented defaults when a key is missing or malformed.
 */
public interface ServicioParametros {

    String CLAVE_MAX_REPORTES_DIARIOS = "reportes_diarios_maximos";
    String CLAVE_RADIO_DUPLICADO = "duplicado_radio_metros";
    String CLAVE_HORAS_DUPLICADO = "duplicado_horas";
    String CLAVE_REPUTACION_VOTO_DOBLE = "voto_reputacion_doble";
    String CLAVE_VOTOS_REQUERIDOS = "votos_requeridos";
    String CLAVE_MAX_RUTAS_GUARDADAS = "rutas_guardadas_maximas";
    String CLAVE_HORAS_SIN_CONFIRMAR = "incidente_vigencia_horas";
    String CLAVE_HORAS_TRAS_CONFIRMACION = "incidente_confirmado_vigencia_horas";
    String CLAVE_RADIO_ALERTA = "alerta_radio_metros";

    int maxReportesDiarios();

    double radioDuplicadoMetros();

    int horasDuplicado();

    int reputacionVotoDoble();

    int votosRequeridos();

    int maxRutasGuardadas();

    int horasSinConfirmar();

    int horasTrasConfirmacion();

    double radioAlertaMetros();

    int vigenciaMinutosCategoria(String codigo);

    /** A deactivated category cannot be used for new reports; old reports are untouched. */
    boolean categoriaActiva(String codigo);
}
