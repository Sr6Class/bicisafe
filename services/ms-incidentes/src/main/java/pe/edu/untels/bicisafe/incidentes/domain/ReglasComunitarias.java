package pe.edu.untels.bicisafe.incidentes.domain;

/**
 * Pure community-consensus rules (HU-11, HU-12, HU-14).
 *
 * <p>Kept free of framework dependencies so it can be unit-tested exhaustively and
 * reused by services and schedulers. Thresholds that ADMIN can change are passed in
 * as arguments; the domain never reads configuration itself.
 */
public final class ReglasComunitarias {

    private static final double METROS_POR_RADIO_TERRESTRE = 6_371_000.0;

    private ReglasComunitarias() {
    }

    /**
     * Resolves the state from the consensus counters.
     *
     * <ul>
     *   <li>3 (configurable) resolution votes win immediately: RESUELTO.</li>
     *   <li>Confirmations and accusations both reach the threshold: the majority wins,
     *       or EN_DISPUTA when tied.</li>
     *   <li>Only confirmations reach it: CONFIRMADO. Only accusations: INVALIDO.</li>
     *   <li>Neither: PENDIENTE. EXPIRADO is terminal.</li>
     * </ul>
     */
    public static EstadoIncidente calcularEstado(
            int votosConfirmar,
            int votosRechazar,
            int denunciasFalso,
            int denunciasDuplicado,
            int votosRequeridos,
            EstadoIncidente estadoActual) {

        if (estadoActual == EstadoIncidente.EXPIRADO) {
            return EstadoIncidente.EXPIRADO;
        }
        int umbral = Math.max(1, votosRequeridos);
        if (votosRechazar >= umbral) {
            return EstadoIncidente.RESUELTO;
        }

        int acusaciones = denunciasFalso + denunciasDuplicado;
        boolean confirmaAlcanzado = votosConfirmar >= umbral;
        boolean acusacionAlcanzado = acusaciones >= umbral;

        if (confirmaAlcanzado && acusacionAlcanzado) {
            if (votosConfirmar > acusaciones) {
                return EstadoIncidente.CONFIRMADO;
            }
            if (acusaciones > votosConfirmar) {
                return EstadoIncidente.INVALIDO;
            }
            return EstadoIncidente.EN_DISPUTA;
        }
        if (confirmaAlcanzado) {
            return EstadoIncidente.CONFIRMADO;
        }
        if (acusacionAlcanzado) {
            return EstadoIncidente.INVALIDO;
        }
        return EstadoIncidente.PENDIENTE;
    }

    /** A cyclist with reputation at or above the threshold casts a double vote (HU-12). */
    public static int pesoVoto(int reputacion, int umbralReputacion) {
        return reputacion >= umbralReputacion ? 2 : 1;
    }

    /** True when a new report is within {@code radioMetros} of another recent one (HU-11). */
    public static boolean esDuplicado(
            double lat1, double lng1, double lat2, double lng2, double radioMetros) {
        return distanciaMetros(lat1, lng1, lat2, lng2) <= radioMetros;
    }

    /** Great-circle distance in metres (Haversine). */
    public static double distanciaMetros(double lat1, double lng1, double lat2, double lng2) {
        double dLat = Math.toRadians(lat2 - lat1);
        double dLng = Math.toRadians(lng2 - lng1);
        double a = Math.sin(dLat / 2) * Math.sin(dLat / 2)
                + Math.cos(Math.toRadians(lat1)) * Math.cos(Math.toRadians(lat2))
                * Math.sin(dLng / 2) * Math.sin(dLng / 2);
        return METROS_POR_RADIO_TERRESTRE * 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));
    }

    /** Daily cap: the Nth report is allowed, the (N+1)th is rejected (HU-11). */
    public static boolean excedeLimiteDiario(long reportesPrevios, int limite) {
        return reportesPrevios >= Math.max(0, limite);
    }
}
