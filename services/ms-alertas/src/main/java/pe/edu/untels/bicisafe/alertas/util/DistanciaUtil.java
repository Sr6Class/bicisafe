package pe.edu.untels.bicisafe.alertas.util;

public final class DistanciaUtil {
    private DistanciaUtil() {}
    public static double calcularDistanciaKm(double lat1, double lon1, double lat2, double lon2) {
        final int R = 6371;
        double dLat = Math.toRadians(lat2 - lat1);
        double dLon = Math.toRadians(lon2 - lon1);
        double a = Math.sin(dLat / 2) * Math.sin(dLat / 2)
                + Math.cos(Math.toRadians(lat1)) * Math.cos(Math.toRadians(lat2))
                * Math.sin(dLon / 2) * Math.sin(dLon / 2);
        double c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));
        return R * c;
    }
    public static double calcularDistanciaMinimaMetros(double pLat, double pLng, java.util.List<double[]> puntos) {
        if (puntos == null || puntos.isEmpty()) return Double.MAX_VALUE;
        double min = Double.MAX_VALUE;
        for (double[] pt : puntos) {
            double d = calcularDistanciaKm(pLat, pLng, pt[0], pt[1]);
            if (d < min) min = d;
        }
        return min * 1000.0;
    }
}
