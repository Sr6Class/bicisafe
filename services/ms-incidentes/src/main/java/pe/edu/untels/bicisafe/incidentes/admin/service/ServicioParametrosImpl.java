package pe.edu.untels.bicisafe.incidentes.admin.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import pe.edu.untels.bicisafe.incidentes.admin.domain.CategoriaConfig;
import pe.edu.untels.bicisafe.incidentes.admin.repository.CategoriaConfigRepository;
import pe.edu.untels.bicisafe.incidentes.admin.repository.ParametroComunitarioRepository;

/** Reads thresholds directly from the database so ADMIN edits take effect immediately. */
@Service
@Transactional(readOnly = true)
public class ServicioParametrosImpl implements ServicioParametros {

    private static final int DEFECTO_MAX_REPORTES_DIARIOS = 10;
    private static final int DEFECTO_RADIO_DUPLICADO_METROS = 50;
    private static final int DEFECTO_HORAS_DUPLICADO = 24;
    private static final int DEFECTO_REPUTACION_VOTO_DOBLE = 20;
    private static final int DEFECTO_VOTOS_REQUERIDOS = 3;
    private static final int DEFECTO_MAX_RUTAS_GUARDADAS = 10;
    private static final int DEFECTO_HORAS_SIN_CONFIRMAR = 2;
    private static final int DEFECTO_HORAS_TRAS_CONFIRMACION = 6;
    private static final int DEFECTO_RADIO_ALERTA_METROS = 500;
    private static final int DEFECTO_VIGENCIA_MINUTOS = 120;

    private final ParametroComunitarioRepository parametroRepository;
    private final CategoriaConfigRepository categoriaRepository;

    public ServicioParametrosImpl(
            ParametroComunitarioRepository parametroRepository,
            CategoriaConfigRepository categoriaRepository) {
        this.parametroRepository = parametroRepository;
        this.categoriaRepository = categoriaRepository;
    }

    @Override
    public int maxReportesDiarios() {
        return entero(CLAVE_MAX_REPORTES_DIARIOS, DEFECTO_MAX_REPORTES_DIARIOS);
    }

    @Override
    public double radioDuplicadoMetros() {
        return decimal(CLAVE_RADIO_DUPLICADO, DEFECTO_RADIO_DUPLICADO_METROS);
    }

    @Override
    public int horasDuplicado() {
        return entero(CLAVE_HORAS_DUPLICADO, DEFECTO_HORAS_DUPLICADO);
    }

    @Override
    public int reputacionVotoDoble() {
        return entero(CLAVE_REPUTACION_VOTO_DOBLE, DEFECTO_REPUTACION_VOTO_DOBLE);
    }

    @Override
    public int votosRequeridos() {
        return entero(CLAVE_VOTOS_REQUERIDOS, DEFECTO_VOTOS_REQUERIDOS);
    }

    @Override
    public int maxRutasGuardadas() {
        return entero(CLAVE_MAX_RUTAS_GUARDADAS, DEFECTO_MAX_RUTAS_GUARDADAS);
    }

    @Override
    public int horasSinConfirmar() {
        return entero(CLAVE_HORAS_SIN_CONFIRMAR, DEFECTO_HORAS_SIN_CONFIRMAR);
    }

    @Override
    public int horasTrasConfirmacion() {
        return entero(CLAVE_HORAS_TRAS_CONFIRMACION, DEFECTO_HORAS_TRAS_CONFIRMACION);
    }

    @Override
    public double radioAlertaMetros() {
        return decimal(CLAVE_RADIO_ALERTA, DEFECTO_RADIO_ALERTA_METROS);
    }

    @Override
    public int vigenciaMinutosCategoria(String codigo) {
        if (codigo == null) {
            return DEFECTO_VIGENCIA_MINUTOS;
        }
        return categoriaRepository.findById(codigo)
                .map(c -> c.getVigenciaMinutos() > 0 ? c.getVigenciaMinutos() : DEFECTO_VIGENCIA_MINUTOS)
                .orElse(DEFECTO_VIGENCIA_MINUTOS);
    }

    @Override
    public boolean categoriaActiva(String codigo) {
        if (codigo == null) {
            return true;
        }
        return categoriaRepository.findById(codigo)
                .map(CategoriaConfig::isActiva)
                .orElse(true);
    }

    private int entero(String clave, int defecto) {
        return (int) Math.round(decimal(clave, defecto));
    }

    private double decimal(String clave, double defecto) {
        return parametroRepository.findById(clave)
                .map(parametro -> {
                    try {
                        return Double.parseDouble(parametro.getValor().trim());
                    } catch (RuntimeException ex) {
                        return defecto;
                    }
                })
                .orElse(defecto);
    }
}
