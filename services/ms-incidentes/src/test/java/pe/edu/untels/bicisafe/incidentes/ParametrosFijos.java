package pe.edu.untels.bicisafe.incidentes;

import pe.edu.untels.bicisafe.incidentes.admin.service.ServicioParametros;

/** Mutable test double for hot-reloadable parameters. */
public class ParametrosFijos implements ServicioParametros {

    public int maxReportesDiarios = 10;
    public double radioDuplicadoMetros = 50;
    public int horasDuplicado = 24;
    public int reputacionVotoDoble = 20;
    public int votosRequeridos = 3;
    public int maxRutasGuardadas = 10;
    public int horasSinConfirmar = 2;
    public int horasTrasConfirmacion = 6;
    public double radioAlertaMetros = 500;
    public boolean categoriaActiva = true;

    @Override public int maxReportesDiarios() { return maxReportesDiarios; }
    @Override public double radioDuplicadoMetros() { return radioDuplicadoMetros; }
    @Override public int horasDuplicado() { return horasDuplicado; }
    @Override public int reputacionVotoDoble() { return reputacionVotoDoble; }
    @Override public int votosRequeridos() { return votosRequeridos; }
    @Override public int maxRutasGuardadas() { return maxRutasGuardadas; }
    @Override public int horasSinConfirmar() { return horasSinConfirmar; }
    @Override public int horasTrasConfirmacion() { return horasTrasConfirmacion; }
    @Override public double radioAlertaMetros() { return radioAlertaMetros; }
    @Override public int vigenciaMinutosCategoria(String codigo) { return 120; }
    @Override public boolean categoriaActiva(String codigo) { return categoriaActiva; }
}