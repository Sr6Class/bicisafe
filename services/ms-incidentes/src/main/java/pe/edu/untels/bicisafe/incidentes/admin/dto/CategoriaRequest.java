package pe.edu.untels.bicisafe.incidentes.admin.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public record CategoriaRequest(
        @NotBlank @Size(max = 30) String codigo,
        @NotBlank @Size(max = 80) String nombre,
        String icono,
        @Positive Integer vigenciaMinutos,
        Boolean activa) {
}
