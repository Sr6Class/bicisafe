package pe.edu.untels.bicisafe.incidentes.admin.dto;

import jakarta.validation.constraints.NotBlank;

public record ActualizarParametroRequest(
        @NotBlank String clave,
        @NotBlank String valor) {
}
