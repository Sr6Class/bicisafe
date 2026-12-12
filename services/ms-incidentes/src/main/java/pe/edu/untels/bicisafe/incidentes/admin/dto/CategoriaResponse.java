package pe.edu.untels.bicisafe.incidentes.admin.dto;

public record CategoriaResponse(
        String codigo,
        String nombre,
        String icono,
        int vigenciaMinutos,
        boolean activa) {
}
