package pe.edu.untels.bicisafe.compartido.geo;

import java.text.Normalizer;
import java.util.Locale;
import java.util.Set;

/** Detects a Lima district inside a free-text location (used by stats and reports). */
public final class DistritosLima {

    public static final String SIN_DISTRITO = "Sin distrito";

    private static final Set<String> DISTRITOS = Set.of(
            "LIMA", "ANCON", "ATE", "BARRANCO", "BREÑA", "CHORRILLOS", "CIENEGUILLA",
            "COMAS", "EL AGUSTINO", "INDEPENDENCIA", "JESUS MARIA", "LA MOLINA",
            "LA PERLA", "LA PUNTILLANA", "LOS OLIVOS", "LURANCY", "LURIGANCHO",
            "MAGDALENA", "MIRAFLORES", "MONTERRICO", "OBRAS", "PACHACAMAC", "PUCUSANA",
            "PUEBLO LIBRE", "PUENTE PIEDRA", "PUNTA HERMOSA", "PUNTA NEGRA", "RIMAC",
            "SAN BARTOLO", "SAN BORJA", "SAN ISIDRO", "SAN JUAN DE LURIGANCHO",
            "SAN JUAN DE MIRAFLORES", "SAN LUIS", "SAN MARTIN DE PORRES", "SAN MIGUEL",
            "SANTA ANITA", "SANTA MARIA DEL MAR", "SANTA ROSA", "SANTIAGO DE SURCO",
            "SURQUILLO", "VILLA EL SALVADOR", "VILLA MARIA", "CALLAO", "BELLAVISTA",
            "CARMEN DE LA LEGUA", "VENTANILLA");

    private DistritosLima() {
    }

    public static String detectar(String texto) {
        String normalizado = sinAcentos(texto == null ? "" : texto);
        String encontrado = "";
        // Longest match wins: "Miraflores, Lima" must resolve to Miraflores, not Lima.
        for (String distrito : DISTRITOS) {
            if (normalizado.contains(sinAcentos(distrito)) && distrito.length() > encontrado.length()) {
                encontrado = distrito;
            }
        }
        return encontrado.isEmpty() ? SIN_DISTRITO : encontrado;
    }

    private static String sinAcentos(String texto) {
        return Normalizer.normalize(texto.toUpperCase(Locale.ROOT), Normalizer.Form.NFD)
                .replaceAll("\\p{InCombiningDiacriticalMarks}+", "");
    }
}
