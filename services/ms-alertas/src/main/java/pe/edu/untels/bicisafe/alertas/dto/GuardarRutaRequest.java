package pe.edu.untels.bicisafe.alertas.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.NotEmpty;
import java.util.List;

/** Payload sent by cyclists to save a frequent route. */
public record GuardarRutaRequest(
        @NotBlank String nombre,
        String origenNombre,
        String destinoNombre,
        @NotNull Double latOrigen,
        @NotNull Double lngOrigen,
        @NotNull Double latDestino,
        @NotNull Double lngDestino,
        @NotNull Double distanciaKm,
        @NotNull Long duracionMin,
        @NotEmpty List<double[]> puntos) {
}