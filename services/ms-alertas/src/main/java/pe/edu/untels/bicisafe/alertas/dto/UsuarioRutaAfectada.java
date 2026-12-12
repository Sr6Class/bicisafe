package pe.edu.untels.bicisafe.alertas.dto;

import java.util.UUID;

/** Cyclist affected by a confirmed incident near their saved route (HU-17). */
public record UsuarioRutaAfectada(
        UUID usuarioId, String correo, String nombre, String nombreRuta) {
}